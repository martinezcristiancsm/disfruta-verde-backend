package com.gestion.backend.dto;

import com.gestion.backend.model.EstadoTarea;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public record TareaRequest(
        @NotBlank(message = "El título es obligatorio") String titulo,
        String descripcion,
        EstadoTarea estado,
        LocalDateTime fechaProgramada,
        Long clienteId,
        String calendarEventId,
        Long presupuestoId
) {}
