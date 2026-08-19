package com.gestion.backend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mensajes_diseno")
public class MensajeDiseno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long sesionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RolMensajeDiseno rol;

    @Column(length = 2000)
    private String texto;

    /** Evita tener que consultar la tabla de imágenes para saber si este mensaje tiene una asociada. */
    @Column(nullable = false)
    private boolean tieneImagen = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = com.gestion.backend.FechaHoraArgentina.ahora();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSesionId() { return sesionId; }
    public void setSesionId(Long sesionId) { this.sesionId = sesionId; }
    public RolMensajeDiseno getRol() { return rol; }
    public void setRol(RolMensajeDiseno rol) { this.rol = rol; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public boolean isTieneImagen() { return tieneImagen; }
    public void setTieneImagen(boolean tieneImagen) { this.tieneImagen = tieneImagen; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
