package com.gestion.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "imagenes_mensaje_diseno")
public class ImagenMensajeDiseno {

    @Id
    private Long mensajeId;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] datos;

    @Column(nullable = false)
    private String tipo;

    public Long getMensajeId() { return mensajeId; }
    public void setMensajeId(Long mensajeId) { this.mensajeId = mensajeId; }
    public byte[] getDatos() { return datos; }
    public void setDatos(byte[] datos) { this.datos = datos; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}
