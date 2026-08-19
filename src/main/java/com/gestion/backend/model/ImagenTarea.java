package com.gestion.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "imagenes_tarea")
public class ImagenTarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long tareaId;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] datos;

    @Column(nullable = false)
    private String tipo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTareaId() { return tareaId; }
    public void setTareaId(Long tareaId) { this.tareaId = tareaId; }
    public byte[] getDatos() { return datos; }
    public void setDatos(byte[] datos) { this.datos = datos; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}
