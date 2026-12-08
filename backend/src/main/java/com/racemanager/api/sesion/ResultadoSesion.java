package com.racemanager.api.sesion;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Resultado oficial de un piloto en una sesión (tabla {@code resultado_sesion}). */
@Entity
@Table(name = "resultado_sesion")
public class ResultadoSesion {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "sesion_id", nullable = false)
    private Long sesionId;
    @Column(name = "piloto_id", nullable = false)
    private Long pilotoId;
    private Integer posicion;
    @Column(name = "vueltas_completadas")
    private Integer vueltasCompletadas;
    @Column(name = "tiempo_total_ms")
    private Long tiempoTotalMs;
    @Column(name = "mejor_vuelta_ms")
    private Long mejorVueltaMs;
    @Column(precision = 6, scale = 2)
    private BigDecimal puntos;

    protected ResultadoSesion() { }

    public ResultadoSesion(Long sesionId, Long pilotoId, Integer posicion, Integer vueltasCompletadas,
                           Long tiempoTotalMs, Long mejorVueltaMs, BigDecimal puntos) {
        this.sesionId = sesionId;
        this.pilotoId = pilotoId;
        this.posicion = posicion;
        this.vueltasCompletadas = vueltasCompletadas;
        this.tiempoTotalMs = tiempoTotalMs;
        this.mejorVueltaMs = mejorVueltaMs;
        this.puntos = puntos;
    }

    public Long getId() { return id; }
    public Long getSesionId() { return sesionId; }
    public Long getPilotoId() { return pilotoId; }
    public Integer getPosicion() { return posicion; }
    public Integer getVueltasCompletadas() { return vueltasCompletadas; }
    public Long getTiempoTotalMs() { return tiempoTotalMs; }
    public Long getMejorVueltaMs() { return mejorVueltaMs; }
    public BigDecimal getPuntos() { return puntos; }
}
