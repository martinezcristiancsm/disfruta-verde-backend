package com.gestion.backend.controller;

import com.gestion.backend.model.ImagenTarea;
import com.gestion.backend.repository.ImagenTareaRepository;
import com.gestion.backend.repository.TareaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tareas/{tareaId}/imagenes")
public class ImagenTareaController {

    private static final long TAMANO_MAXIMO = 5 * 1024 * 1024;

    private final ImagenTareaRepository imagenRepository;
    private final TareaRepository tareaRepository;

    public ImagenTareaController(ImagenTareaRepository imagenRepository, TareaRepository tareaRepository) {
        this.imagenRepository = imagenRepository;
        this.tareaRepository = tareaRepository;
    }

    @GetMapping
    public List<Long> listar(@PathVariable Long tareaId) {
        return imagenRepository.findByTareaIdOrderByIdAsc(tareaId).stream()
                .map(ImagenTareaRepository.IdProjection::getId)
                .toList();
    }

    @GetMapping("/{imagenId}")
    public ResponseEntity<byte[]> obtener(@PathVariable Long tareaId, @PathVariable Long imagenId) {
        return imagenRepository.findByIdAndTareaId(imagenId, tareaId)
                .map(img -> ResponseEntity.ok().contentType(MediaType.parseMediaType(img.getTipo())).body(img.getDatos()))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Map<String, Long>> subir(@PathVariable Long tareaId, @RequestParam("archivo") MultipartFile archivo) throws IOException {
        if (!tareaRepository.existsById(tareaId)) {
            return ResponseEntity.notFound().build();
        }
        validar(archivo);
        ImagenTarea imagen = new ImagenTarea();
        imagen.setTareaId(tareaId);
        imagen.setDatos(archivo.getBytes());
        imagen.setTipo(archivo.getContentType());
        imagen = imagenRepository.save(imagen);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", imagen.getId()));
    }

    @DeleteMapping("/{imagenId}")
    public ResponseEntity<Void> eliminar(@PathVariable Long tareaId, @PathVariable Long imagenId) {
        return imagenRepository.findByIdAndTareaId(imagenId, tareaId)
                .map(img -> {
                    imagenRepository.delete(img);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private void validar(MultipartFile archivo) {
        if (archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo está vacío");
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La imagen supera el tamaño máximo de 5MB");
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !tipo.startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo debe ser una imagen");
        }
    }
}
