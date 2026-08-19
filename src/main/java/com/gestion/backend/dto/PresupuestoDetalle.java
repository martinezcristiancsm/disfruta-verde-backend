package com.gestion.backend.dto;

import com.gestion.backend.model.LineaPresupuesto;
import com.gestion.backend.model.Presupuesto;

import java.util.List;

/** Cabecera de presupuesto junto a sus líneas; se arman a mano porque no hay relación JPA entre ambas tablas. */
public record PresupuestoDetalle(Presupuesto presupuesto, List<LineaPresupuesto> lineas) {}
