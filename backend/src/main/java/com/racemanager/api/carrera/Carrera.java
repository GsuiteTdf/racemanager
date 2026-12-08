package com.racemanager.api.carrera;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Carrera o fecha del calendario (tabla {@code carrera}).
 * Flujo: PROGRAMADA → (importación confirmada) CARGADA → (publicación) PUBLICADA.
 */
@Entity
@Table(name = "carrera")
public class Carrera {
    public enum Estado { PROGRAMADA, CARGADA, PUBLICADA, CANCELADA }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "liga_id", nullable = false)
    private Long ligaId;
    @Column(name = "circuito_id", nullable = false)
    private Long circuitoId;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.PROGRAMADA;
    @Column(columnDefinition = "TEXT")
    private String notas;
    @Column(name = "publicada_en")
    private LocalDateTime publicadaEn;
    @Column(name = "publicada_por")
    private Long publicadaPor;

    protected Carrera() { }

    public Carrera(Long ligaId, Long circuitoId, String nombre, LocalDateTime fechaHora) {
        this.ligaId = ligaId;
        this.circuitoId = circuitoId;
        this.nombre = nombre;
        this.fechaHora = fechaHora;
    }

    /** Registra la publicación: requisito de la restricción ck_carrera_publicacion. */
    public void publicar(Long usuarioId, LocalDateTime momento) {
        this.estado = Estado.PUBLICADA;
        this.publicadaPor = usuarioId;
        this.publicadaEn = momento;
    }

    public Long getId() { return id; }
    public Long getLigaId() { return ligaId; }
    public Long getCircuitoId() { return circuitoId; }
    public String getNombre() { return nombre; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    public LocalDateTime getPublicadaEn() { return publicadaEn; }
    public Long getPublicadaPor() { return publicadaPor; }
}
