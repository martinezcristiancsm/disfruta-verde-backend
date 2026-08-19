package com.gestion.backend;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * El JVM corre con TimeZone por defecto UTC (ver BackendApplication, es necesario para que el
 * driver de Postgres no falle), así que LocalDateTime.now() ya no devuelve la hora de Argentina.
 * Este helper centraliza el cálculo de la hora local real para los timestamps de "fechaCreacion".
 */
public class FechaHoraArgentina {

    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");

    public static LocalDateTime ahora() {
        return LocalDateTime.now(ZONA);
    }

    private FechaHoraArgentina() {}
}
