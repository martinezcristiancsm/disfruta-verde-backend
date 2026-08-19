package com.gestion.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "tareas")
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Column(nullable = false)
    private String titulo;

    @Column(length = 2000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoTarea estado = EstadoTarea.PENDIENTE;

    /** Fecha y hora programada de la tarea; es lo que se muestra en el calendario. */
    private LocalDateTime fechaProgramada;

    /** Id del evento correspondiente en el Calendario nativo del dispositivo (iOS), si fue sincronizado. */
    private String calendarEventId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    /** Referencia simple sin FK al presupuesto del que salió esta tarea, si aplica. */
    private Long presupuestoId;

    /** Snapshot del título del presupuesto al momento de asociarlo, para mostrarlo aunque el presupuesto se borre después. */
    private String presupuestoTitulo;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = com.gestion.backend.FechaHoraArgentina.ahora();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public EstadoTarea getEstado() { return estado; }
    public void setEstado(EstadoTarea estado) { this.estado = estado; }
    public LocalDateTime getFechaProgramada() { return fechaProgramada; }
    public void setFechaProgramada(LocalDateTime fechaProgramada) { this.fechaProgramada = fechaProgramada; }
    public String getCalendarEventId() { return calendarEventId; }
    public void setCalendarEventId(String calendarEventId) { this.calendarEventId = calendarEventId; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Long getPresupuestoId() { return presupuestoId; }
    public void setPresupuestoId(Long presupuestoId) { this.presupuestoId = presupuestoId; }
    public String getPresupuestoTitulo() { return presupuestoTitulo; }
    public void setPresupuestoTitulo(String presupuestoTitulo) { this.presupuestoTitulo = presupuestoTitulo; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
