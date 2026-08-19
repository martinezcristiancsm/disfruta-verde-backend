package com.gestion.backend.repository;

import com.gestion.backend.model.MensajeDiseno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MensajeDisenoRepository extends JpaRepository<MensajeDiseno, Long> {
    List<MensajeDiseno> findBySesionIdOrderByIdAsc(Long sesionId);
    Optional<MensajeDiseno> findFirstBySesionIdAndTieneImagenTrueOrderByIdDesc(Long sesionId);
    void deleteBySesionId(Long sesionId);
}
