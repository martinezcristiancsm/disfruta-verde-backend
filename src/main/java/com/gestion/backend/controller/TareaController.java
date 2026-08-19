package com.gestion.backend.controller;

import com.gestion.backend.dto.TareaRequest;
import com.gestion.backend.model.EstadoTarea;
import com.gestion.backend.model.Presupuesto;
import com.gestion.backend.model.Tarea;
import com.gestion.backend.repository.ClienteRepository;
import com.gestion.backend.repository.ImagenTareaRepository;
import com.gestion.backend.repository.PresupuestoRepository;
import com.gestion.backend.repository.TareaRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tareas")
public class TareaController {

    private final TareaRepository tareaRepository;
    private final ClienteRepository clienteRepository;
    private final ImagenTareaRepository imagenTareaRepository;
    private final PresupuestoRepository presupuestoRepository;

    public TareaController(TareaRepository tareaRepository, ClienteRepository clienteRepository,
                            ImagenTareaRepository imagenTareaRepository, PresupuestoRepository presupuestoRepository) {
        this.tareaRepository = tareaRepository;
        this.clienteRepository = clienteRepository;
        this.imagenTareaRepository = imagenTareaRepository;
        this.presupuestoRepository = presupuestoRepository;
    }

    @GetMapping
    public List<Tarea> listar(@RequestParam(required = false) Long clienteId,
                              @RequestParam(required = false) EstadoTarea estado) {
        if (clienteId != null) {
            return tareaRepository.findByClienteId(clienteId);
        }
        if (estado != null) {
            return tareaRepository.findByEstado(estado);
        }
        return tareaRepository.findAll();
    }

    /** Tareas programadas dentro de un rango de fechas, para la vista de calendario. */
    @GetMapping("/calendario")
    public List<Tarea> calendario(@RequestParam LocalDate desde, @RequestParam LocalDate hasta) {
        return tareaRepository.findByFechaProgramadaBetweenOrderByFechaProgramadaAsc(
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tarea> obtener(@PathVariable Long id) {
        return tareaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Tarea crear(@Valid @RequestBody TareaRequest request) {
        Tarea tarea = new Tarea();
        aplicar(request, tarea);
        return tareaRepository.save(tarea);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tarea> actualizar(@PathVariable Long id, @Valid @RequestBody TareaRequest request) {
        return tareaRepository.findById(id).map(tarea -> {
            aplicar(request, tarea);
            return ResponseEntity.ok(tareaRepository.save(tarea));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!tareaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        imagenTareaRepository.deleteByTareaId(id);
        tareaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void aplicar(TareaRequest request, Tarea tarea) {
        tarea.setTitulo(request.titulo());
        tarea.setDescripcion(request.descripcion());
        if (request.estado() != null) {
            tarea.setEstado(request.estado());
        }
        tarea.setFechaProgramada(request.fechaProgramada());
        tarea.setCalendarEventId(request.calendarEventId());
        if (request.clienteId() != null) {
            tarea.setCliente(clienteRepository.findById(request.clienteId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "No existe el cliente con id " + request.clienteId())));
        } else {
            tarea.setCliente(null);
        }
        tarea.setPresupuestoId(request.presupuestoId());
        if (request.presupuestoId() != null) {
            tarea.setPresupuestoTitulo(presupuestoRepository.findById(request.presupuestoId())
                    .map(Presupuesto::getTitulo)
                    .orElse(null));
        } else {
            tarea.setPresupuestoTitulo(null);
        }
    }
}
