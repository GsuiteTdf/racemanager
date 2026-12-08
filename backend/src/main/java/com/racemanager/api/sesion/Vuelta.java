package com.racemanager.api.sesion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Vuelta de un resultado (tabla {@code vuelta}). Válida si no registró cortes de pista. */
@Entity
@Table(name = "vuelta")
public class Vuelta {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "resultado_sesion_id", nullable = false)
    private Long resultadoSesionId;
    @Column(name = "numero_vuelta", nullable = false)
    private int numeroVuelta;
    @Column(name = "tiempo_total_ms", nullable = false)
    private long tiempoTotalMs;
    @Column(name = "sector1_ms")
    private Long sector1Ms;
    @Column(name = "sector2_ms")
    private Long sector2Ms;
    @Column(name = "sector3_ms")
    private Long sector3Ms;
    @Column(nullable = false)
    private boolean valida = true;

    protected Vuelta() { }

    public Vuelta(Long resultadoSesionId, int numeroVuelta, long tiempoTotalMs,
                  Long sector1Ms, Long sector2Ms, Long sector3Ms, boolean valida) {
        this.resultadoSesionId = resultadoSesionId;
        this.numeroVuelta = numeroVuelta;
        this.tiempoTotalMs = tiempoTotalMs;
        this.sector1Ms = sector1Ms;
        this.sector2Ms = sector2Ms;
        this.sector3Ms = sector3Ms;
        this.valida = valida;
    }

    public Long getId() { return id; }
    public Long getResultadoSesionId() { return resultadoSesionId; }
    public int getNumeroVuelta() { return numeroVuelta; }
    public long getTiempoTotalMs() { return tiempoTotalMs; }
    public boolean isValida() { return valida; }
}
