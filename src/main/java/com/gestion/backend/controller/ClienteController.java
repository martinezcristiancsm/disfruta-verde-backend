package com.gestion.backend.controller;

import com.gestion.backend.model.Cliente;
import com.gestion.backend.repository.ClienteRepository;
import com.gestion.backend.repository.ImagenClienteRepository;
import com.gestion.backend.repository.TareaRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final TareaRepository tareaRepository;
    private final ImagenClienteRepository imagenClienteRepository;

    public ClienteController(ClienteRepository clienteRepository, TareaRepository tareaRepository,
                              ImagenClienteRepository imagenClienteRepository) {
        this.clienteRepository = clienteRepository;
        this.tareaRepository = tareaRepository;
        this.imagenClienteRepository = imagenClienteRepository;
    }

    @GetMapping
    public List<Cliente> listar(@RequestParam(required = false) String busqueda) {
        if (busqueda != null && !busqueda.isBlank()) {
            return clienteRepository.findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCase(busqueda, busqueda);
        }
        return clienteRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> obtener(@PathVariable Long id) {
        return clienteRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Cliente crear(@Valid @RequestBody Cliente cliente) {
        cliente.setId(null);
        return clienteRepository.save(cliente);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cliente> actualizar(@PathVariable Long id, @Valid @RequestBody Cliente datos) {
        return clienteRepository.findById(id).map(cliente -> {
            cliente.setNombre(datos.getNombre());
            cliente.setApellido(datos.getApellido());
            cliente.setTelefono(datos.getTelefono());
            cliente.setEmail(datos.getEmail());
            cliente.setNotas(datos.getNotas());
            return ResponseEntity.ok(clienteRepository.save(cliente));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!clienteRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        if (!tareaRepository.findByClienteId(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        imagenClienteRepository.deleteByClienteId(id);
        clienteRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
