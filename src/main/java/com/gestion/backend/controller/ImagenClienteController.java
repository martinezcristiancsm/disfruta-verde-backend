package com.gestion.backend.controller;

import com.gestion.backend.model.ImagenCliente;
import com.gestion.backend.repository.ClienteRepository;
import com.gestion.backend.repository.ImagenClienteRepository;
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
@RequestMapping("/api/clientes/{clienteId}/imagenes")
public class ImagenClienteController {

    private static final long TAMANO_MAXIMO = 5 * 1024 * 1024;

    private final ImagenClienteRepository imagenRepository;
    private final ClienteRepository clienteRepository;

    public ImagenClienteController(ImagenClienteRepository imagenRepository, ClienteRepository clienteRepository) {
        this.imagenRepository = imagenRepository;
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public List<Long> listar(@PathVariable Long clienteId) {
        return imagenRepository.findByClienteIdOrderByIdAsc(clienteId).stream()
                .map(ImagenClienteRepository.IdProjection::getId)
                .toList();
    }

    @GetMapping("/{imagenId}")
    public ResponseEntity<byte[]> obtener(@PathVariable Long clienteId, @PathVariable Long imagenId) {
        return imagenRepository.findByIdAndClienteId(imagenId, clienteId)
                .map(img -> ResponseEntity.ok().contentType(MediaType.parseMediaType(img.getTipo())).body(img.getDatos()))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Map<String, Long>> subir(@PathVariable Long clienteId, @RequestParam("archivo") MultipartFile archivo) throws IOException {
        if (!clienteRepository.existsById(clienteId)) {
            return ResponseEntity.notFound().build();
        }
        validar(archivo);
        ImagenCliente imagen = new ImagenCliente();
        imagen.setClienteId(clienteId);
        imagen.setDatos(archivo.getBytes());
        imagen.setTipo(archivo.getContentType());
        imagen = imagenRepository.save(imagen);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", imagen.getId()));
    }

    @DeleteMapping("/{imagenId}")
    public ResponseEntity<Void> eliminar(@PathVariable Long clienteId, @PathVariable Long imagenId) {
        return imagenRepository.findByIdAndClienteId(imagenId, clienteId)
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
