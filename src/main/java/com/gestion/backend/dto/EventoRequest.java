package com.gestion.backend.dto;

import java.time.LocalDateTime;

public record EventoRequest(
        String titulo,
        String descripcion,
        LocalDateTime fecha,
        String calendarEventId
) {}
