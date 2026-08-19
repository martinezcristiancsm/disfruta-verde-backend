package com.gestion.backend.repository;

import com.gestion.backend.model.EstadoTarea;
import com.gestion.backend.model.Tarea;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface TareaRepository extends JpaRepository<Tarea, Long> {
    List<Tarea> findByClienteId(Long clienteId);
    List<Tarea> findByEstado(EstadoTarea estado);
    List<Tarea> findByFechaProgramadaBetweenOrderByFechaProgramadaAsc(LocalDateTime desde, LocalDateTime hasta);
}
