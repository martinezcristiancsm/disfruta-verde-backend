package com.gestion.backend.repository;

import com.gestion.backend.model.ImagenMensajeDiseno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImagenMensajeDisenoRepository extends JpaRepository<ImagenMensajeDiseno, Long> {
    void deleteByMensajeIdIn(List<Long> mensajeIds);
}
