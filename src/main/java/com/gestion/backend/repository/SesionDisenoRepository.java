package com.gestion.backend.repository;

import com.gestion.backend.model.SesionDiseno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SesionDisenoRepository extends JpaRepository<SesionDiseno, Long> {
    List<SesionDiseno> findByClienteIdOrderByFechaCreacionDesc(Long clienteId);
    List<SesionDiseno> findAllByOrderByFechaCreacionDesc();
}
