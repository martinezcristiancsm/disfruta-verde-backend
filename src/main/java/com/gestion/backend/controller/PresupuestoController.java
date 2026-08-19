package com.gestion.backend.controller;

import com.gestion.backend.dto.LineaPresupuestoRequest;
import com.gestion.backend.dto.PresupuestoDetalle;
import com.gestion.backend.dto.PresupuestoRequest;
import com.gestion.backend.model.LineaPresupuesto;
import com.gestion.backend.model.Presupuesto;
import com.gestion.backend.repository.ClienteRepository;
import com.gestion.backend.repository.LineaPresupuestoRepository;
import com.gestion.backend.repository.PresupuestoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/presupuestos")
public class PresupuestoController {

    private final PresupuestoRepository presupuestoRepository;
    private final LineaPresupuestoRepository lineaRepository;
    private final ClienteRepository clienteRepository;

    public PresupuestoController(PresupuestoRepository presupuestoRepository,
                                  LineaPresupuestoRepository lineaRepository,
                                  ClienteRepository clienteRepository) {
        this.presupuestoRepository = presupuestoRepository;
        this.lineaRepository = lineaRepository;
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public List<Presupuesto> listar(@RequestParam(required = false) Long clienteId) {
        if (clienteId != null) {
            return presupuestoRepository.findByClienteId(clienteId);
        }
        return presupuestoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PresupuestoDetalle> obtener(@PathVariable Long id) {
        return presupuestoRepository.findById(id)
                .map(p -> ResponseEntity.ok(new PresupuestoDetalle(p, lineaRepository.findByPresupuestoIdOrderByIdAsc(id))))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public PresupuestoDetalle crear(@Valid @RequestBody PresupuestoRequest request) {
        return guardarConLineas(request, new Presupuesto());
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<PresupuestoDetalle> actualizar(@PathVariable Long id, @Valid @RequestBody PresupuestoRequest request) {
        return presupuestoRepository.findById(id).map(p -> {
            lineaRepository.deleteByPresupuestoId(id);
            return ResponseEntity.ok(guardarConLineas(request, p));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!presupuestoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        lineaRepository.deleteByPresupuestoId(id);
        presupuestoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private PresupuestoDetalle guardarConLineas(PresupuestoRequest request, Presupuesto presupuesto) {
        presupuesto.setTitulo(request.titulo());
        presupuesto.setNotas(request.notas());
        presupuesto.setClienteId(request.clienteId());
        if (request.clienteId() != null) {
            clienteRepository.findById(request.clienteId()).ifPresentOrElse(cliente -> {
                presupuesto.setClienteNombre(cliente.getNombre());
                presupuesto.setClienteApellido(cliente.getApellido());
            }, () -> {
                presupuesto.setClienteNombre(null);
                presupuesto.setClienteApellido(null);
            });
        } else {
            presupuesto.setClienteNombre(null);
            presupuesto.setClienteApellido(null);
        }

        BigDecimal total = BigDecimal.ZERO;
        List<LineaPresupuesto> lineas = new ArrayList<>();
        for (LineaPresupuestoRequest lr : request.lineas()) {
            LineaPresupuesto linea = new LineaPresupuesto();
            linea.setItemId(lr.itemId());
            linea.setNombre(lr.nombre());
            linea.setDescripcion(lr.descripcion());
            linea.setPrecioUnitario(lr.precioUnitario());
            linea.setUnidad(lr.unidad());
            linea.setCantidad(lr.cantidad());
            BigDecimal subtotal = lr.precioUnitario().multiply(lr.cantidad());
            linea.setSubtotal(subtotal);
            total = total.add(subtotal);
            lineas.add(linea);
        }
        presupuesto.setTotal(total);

        Presupuesto guardado = presupuestoRepository.save(presupuesto);
        for (LineaPresupuesto linea : lineas) {
            linea.setPresupuestoId(guardado.getId());
        }
        List<LineaPresupuesto> lineasGuardadas = lineaRepository.saveAll(lineas);
        return new PresupuestoDetalle(guardado, lineasGuardadas);
    }
}
