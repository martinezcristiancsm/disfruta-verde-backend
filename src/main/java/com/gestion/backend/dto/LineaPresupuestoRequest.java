package com.gestion.backend.dto;

import com.gestion.backend.model.UnidadItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LineaPresupuestoRequest(
        Long itemId,
        @NotBlank(message = "El nombre de la línea es obligatorio") String nombre,
        String descripcion,
        @NotNull(message = "El precio unitario es obligatorio") BigDecimal precioUnitario,
        UnidadItem unidad,
        @NotNull(message = "La cantidad es obligatoria") BigDecimal cantidad
) {}
