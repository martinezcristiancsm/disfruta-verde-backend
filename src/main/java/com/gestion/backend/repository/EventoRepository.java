package com.gestion.backend.repository;

import com.gestion.backend.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {
    List<Evento> findByFechaBetweenOrderByFechaAsc(LocalDateTime desde, LocalDateTime hasta);
    List<Evento> findByFechaIsNullOrderByFechaCreacionDesc();
}
