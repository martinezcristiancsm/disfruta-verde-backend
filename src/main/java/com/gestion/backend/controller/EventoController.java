package com.gestion.backend.controller;

import com.gestion.backend.dto.EventoRequest;
import com.gestion.backend.model.Evento;
import com.gestion.backend.repository.EventoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final EventoRepository eventoRepository;

    public EventoController(EventoRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    @GetMapping
    public List<Evento> listar() {
        return eventoRepository.findAll();
    }

    /** Eventos con fecha dentro de un rango, para la vista de calendario. */
    @GetMapping("/calendario")
    public List<Evento> calendario(@RequestParam LocalDate desde, @RequestParam LocalDate hasta) {
        return eventoRepository.findByFechaBetweenOrderByFechaAsc(
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    /** Eventos sin fecha asignada, para mostrarlos en una sección aparte. */
    @GetMapping("/sin-fecha")
    public List<Evento> sinFecha() {
        return eventoRepository.findByFechaIsNullOrderByFechaCreacionDesc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Evento> obtener(@PathVariable Long id) {
        return eventoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Evento crear(@RequestBody EventoRequest request) {
        Evento evento = new Evento();
        aplicar(request, evento);
        return eventoRepository.save(evento);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Evento> actualizar(@PathVariable Long id, @RequestBody EventoRequest request) {
        return eventoRepository.findById(id).map(evento -> {
            aplicar(request, evento);
            return ResponseEntity.ok(eventoRepository.save(evento));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!eventoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        eventoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void aplicar(EventoRequest request, Evento evento) {
        evento.setTitulo(request.titulo());
        evento.setDescripcion(request.descripcion());
        evento.setFecha(request.fecha());
        evento.setCalendarEventId(request.calendarEventId());
    }
}
