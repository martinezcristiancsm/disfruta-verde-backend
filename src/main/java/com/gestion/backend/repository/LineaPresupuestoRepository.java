package com.gestion.backend.repository;

import com.gestion.backend.model.LineaPresupuesto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LineaPresupuestoRepository extends JpaRepository<LineaPresupuesto, Long> {
    List<LineaPresupuesto> findByPresupuestoIdOrderByIdAsc(Long presupuestoId);
    void deleteByPresupuestoId(Long presupuestoId);
}
