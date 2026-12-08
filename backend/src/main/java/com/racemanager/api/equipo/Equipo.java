package com.racemanager.api.equipo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Equipo de una liga (tabla {@code equipo}). En el MVP solo se registra el nombre. */
@Entity
@Table(name = "equipo")
public class Equipo {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "liga_id", nullable = false)
    private Long ligaId;
    @Column(nullable = false, length = 120)
    private String nombre;
    @Column(nullable = false)
    private boolean activo = true;

    protected Equipo() { }

    public Equipo(Long ligaId, String nombre) {
        this.ligaId = ligaId;
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public Long getLigaId() { return ligaId; }
    public String getNombre() { return nombre; }
    public boolean isActivo() { return activo; }
}
