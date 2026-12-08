package com.racemanager.api.circuito;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Catálogo de circuitos (tabla {@code circuito}); compartido por todas las ligas. */
@Entity
@Table(name = "circuito")
public class Circuito {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 150)
    private String nombre;
    @Column(length = 80)
    private String pais;
    @Column(name = "longitud_metros")
    private Integer longitudMetros;
    @Column(name = "cantidad_curvas")
    private Integer cantidadCurvas;
    @Column(nullable = false)
    private boolean activo = true;

    protected Circuito() { }

    public Circuito(String nombre, String pais, Integer longitudMetros, Integer cantidadCurvas) {
        this.nombre = nombre;
        this.pais = pais;
        this.longitudMetros = longitudMetros;
        this.cantidadCurvas = cantidadCurvas;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getPais() { return pais; }
    public Integer getLongitudMetros() { return longitudMetros; }
    public Integer getCantidadCurvas() { return cantidadCurvas; }
    public boolean isActivo() { return activo; }
}
