package com.gestion.backend.dto;

import com.gestion.backend.model.TipoItem;
import com.gestion.backend.model.UnidadItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ItemRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        String descripcion,
        @NotNull(message = "El precio es obligatorio") BigDecimal precio,
        @NotNull(message = "La unidad de medida es obligatoria") UnidadItem unidad,
        @NotNull(message = "El tipo es obligatorio") TipoItem tipo
) {}
