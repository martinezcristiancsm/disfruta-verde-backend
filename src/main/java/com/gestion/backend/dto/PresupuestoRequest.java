package com.gestion.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PresupuestoRequest(
        @NotBlank(message = "El título es obligatorio") String titulo,
        Long clienteId,
        String notas,
        @NotEmpty(message = "Agregá al menos una línea") @Valid List<LineaPresupuestoRequest> lineas
) {}
