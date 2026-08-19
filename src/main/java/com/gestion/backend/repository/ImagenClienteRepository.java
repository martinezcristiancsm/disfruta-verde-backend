package com.gestion.backend.repository;

import com.gestion.backend.model.ImagenCliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ImagenClienteRepository extends JpaRepository<ImagenCliente, Long> {

    interface IdProjection {
        Long getId();
    }

    List<IdProjection> findByClienteIdOrderByIdAsc(Long clienteId);

    Optional<ImagenCliente> findByIdAndClienteId(Long id, Long clienteId);

    void deleteByClienteId(Long clienteId);
}
