package com.gestion.backend.controller;

import com.gestion.backend.model.*;
import com.gestion.backend.repository.*;
import com.gestion.backend.service.OpenAiImageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/diseno")
public class DisenoController {

    private static final long TAMANO_MAXIMO = 8 * 1024 * 1024;

    private final SesionDisenoRepository sesionRepository;
    private final MensajeDisenoRepository mensajeRepository;
    private final ImagenMensajeDisenoRepository imagenRepository;
    private final ClienteRepository clienteRepository;
    private final OpenAiImageService openAiImageService;

    public DisenoController(SesionDisenoRepository sesionRepository,
                             MensajeDisenoRepository mensajeRepository,
                             ImagenMensajeDisenoRepository imagenRepository,
                             ClienteRepository clienteRepository,
                             OpenAiImageService openAiImageService) {
        this.sesionRepository = sesionRepository;
        this.mensajeRepository = mensajeRepository;
        this.imagenRepository = imagenRepository;
        this.clienteRepository = clienteRepository;
        this.openAiImageService = openAiImageService;
    }

    @GetMapping("/sesiones")
    public List<SesionDiseno> listarSesiones() {
        return sesionRepository.findAllByOrderByFechaCreacionDesc();
    }

    @GetMapping("/sesiones/{id}")
    public ResponseEntity<Map<String, Object>> obtenerSesion(@PathVariable Long id) {
        Optional<SesionDiseno> sesion = sesionRepository.findById(id);
        if (sesion.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        List<MensajeDiseno> mensajes = mensajeRepository.findBySesionIdOrderByIdAsc(id);
        return ResponseEntity.ok(Map.of("sesion", sesion.get(), "mensajes", mensajes));
    }

    public record CrearSesionRequest(String titulo, Long clienteId) {}

    @PostMapping("/sesiones")
    public ResponseEntity<SesionDiseno> crearSesion(@RequestBody CrearSesionRequest datos) {
        SesionDiseno sesion = new SesionDiseno();
        sesion.setTitulo(datos.titulo());
        if (datos.clienteId() != null) {
            Optional<Cliente> cliente = clienteRepository.findById(datos.clienteId());
            if (cliente.isPresent()) {
                sesion.setClienteId(cliente.get().getId());
                sesion.setClienteNombre(cliente.get().getNombre());
                sesion.setClienteApellido(cliente.get().getApellido());
            }
        }
        SesionDiseno guardada = sesionRepository.save(sesion);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    public record ActualizarSesionRequest(String titulo) {}

    @PutMapping("/sesiones/{id}")
    public ResponseEntity<SesionDiseno> actualizarSesion(@PathVariable Long id, @RequestBody ActualizarSesionRequest datos) {
        return sesionRepository.findById(id)
                .map(sesion -> {
                    sesion.setTitulo(datos.titulo());
                    return ResponseEntity.ok(sesionRepository.save(sesion));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/sesiones/{id}")
    @Transactional
    public ResponseEntity<Void> eliminarSesion(@PathVariable Long id) {
        if (!sesionRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        List<Long> mensajeIds = mensajeRepository.findBySesionIdOrderByIdAsc(id).stream().map(MensajeDiseno::getId).toList();
        imagenRepository.deleteByMensajeIdIn(mensajeIds);
        mensajeRepository.deleteBySesionId(id);
        sesionRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/sesiones/{id}/mensajes")
    public ResponseEntity<Map<String, MensajeDiseno>> enviarMensaje(
            @PathVariable Long id,
            @RequestParam("texto") String texto,
            @RequestParam(value = "imagen", required = false) MultipartFile imagen) throws IOException {

        if (!sesionRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        byte[] imagenBaseDatos;
        String imagenBaseTipo;

        MensajeDiseno mensajeUsuario = new MensajeDiseno();
        mensajeUsuario.setSesionId(id);
        mensajeUsuario.setRol(RolMensajeDiseno.USUARIO);
        mensajeUsuario.setTexto(texto);

        if (imagen != null && !imagen.isEmpty()) {
            validarImagen(imagen);
            imagenBaseDatos = imagen.getBytes();
            imagenBaseTipo = imagen.getContentType();
            mensajeUsuario.setTieneImagen(true);
        } else {
            Optional<MensajeDiseno> ultimaImagen = mensajeRepository.findFirstBySesionIdAndTieneImagenTrueOrderByIdDesc(id);
            if (ultimaImagen.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subí una foto para empezar el diseño.");
            }
            ImagenMensajeDiseno base = imagenRepository.findById(ultimaImagen.get().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Imagen base no encontrada."));
            imagenBaseDatos = base.getDatos();
            imagenBaseTipo = base.getTipo();
        }

        mensajeUsuario = mensajeRepository.save(mensajeUsuario);
        if (mensajeUsuario.isTieneImagen()) {
            guardarImagen(mensajeUsuario.getId(), imagenBaseDatos, imagenBaseTipo);
        }

        byte[] resultado = openAiImageService.editarImagen(imagenBaseDatos, imagenBaseTipo, texto);

        MensajeDiseno mensajeIa = new MensajeDiseno();
        mensajeIa.setSesionId(id);
        mensajeIa.setRol(RolMensajeDiseno.IA);
        mensajeIa.setTieneImagen(true);
        mensajeIa = mensajeRepository.save(mensajeIa);
        guardarImagen(mensajeIa.getId(), resultado, "image/png");

        return ResponseEntity.ok(Map.of("usuario", mensajeUsuario, "ia", mensajeIa));
    }

    @GetMapping("/mensajes/{mensajeId}/imagen")
    public ResponseEntity<byte[]> obtenerImagenMensaje(@PathVariable Long mensajeId) {
        return imagenRepository.findById(mensajeId)
                .map(img -> ResponseEntity.ok().contentType(MediaType.parseMediaType(img.getTipo())).body(img.getDatos()))
                .orElse(ResponseEntity.notFound().build());
    }

    private void guardarImagen(Long mensajeId, byte[] datos, String tipo) {
        ImagenMensajeDiseno imagen = new ImagenMensajeDiseno();
        imagen.setMensajeId(mensajeId);
        imagen.setDatos(datos);
        imagen.setTipo(tipo);
        imagenRepository.save(imagen);
    }

    private void validarImagen(MultipartFile archivo) {
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La imagen supera el tamaño máximo de 8MB");
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !tipo.startsWith("image/")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El archivo debe ser una imagen");
        }
    }
}
