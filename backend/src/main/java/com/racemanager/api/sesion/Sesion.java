package com.racemanager.api.sesion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Sesión de una carrera (tabla {@code sesion}). Se crea al confirmar una importación. */
@Entity
@Table(name = "sesion")
public class Sesion {
    public enum Tipo { PRACTICA, CLASIFICACION, CARRERA }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "carrera_id", nullable = false)
    private Long carreraId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Tipo tipo;
    @Column(nullable = false, length = 100)
    private String nombre;
    @Column(nullable = false)
    private int orden;

    protected Sesion() { }

    public Sesion(Long carreraId, Tipo tipo, String nombre, int orden) {
        this.carreraId = carreraId;
        this.tipo = tipo;
        this.nombre = nombre;
        this.orden = orden;
    }

    public Long getId() { return id; }
    public Long getCarreraId() { return carreraId; }
    public Tipo getTipo() { return tipo; }
    public String getNombre() { return nombre; }
    public int getOrden() { return orden; }
}
