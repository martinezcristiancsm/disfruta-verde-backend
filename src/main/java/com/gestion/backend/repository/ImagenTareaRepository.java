package com.gestion.backend.repository;

import com.gestion.backend.model.ImagenTarea;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ImagenTareaRepository extends JpaRepository<ImagenTarea, Long> {

    interface IdProjection {
        Long getId();
    }

    List<IdProjection> findByTareaIdOrderByIdAsc(Long tareaId);

    Optional<ImagenTarea> findByIdAndTareaId(Long id, Long tareaId);

    void deleteByTareaId(Long tareaId);
}
