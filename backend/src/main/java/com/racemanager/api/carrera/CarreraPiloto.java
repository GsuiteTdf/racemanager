package com.racemanager.api.carrera;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

/** Participante inscripto en una carrera (tabla {@code carrera_piloto}). */
@Entity
@Table(name = "carrera_piloto")
@IdClass(CarreraPiloto.Clave.class)
public class CarreraPiloto {

    @Id
    @Column(name = "carrera_id", nullable = false)
    private Long carreraId;
    @Id
    @Column(name = "piloto_id", nullable = false)
    private Long pilotoId;

    protected CarreraPiloto() { }

    public CarreraPiloto(Long carreraId, Long pilotoId) {
        this.carreraId = carreraId;
        this.pilotoId = pilotoId;
    }

    public Long getCarreraId() { return carreraId; }
    public Long getPilotoId() { return pilotoId; }

    /** Clave compuesta (carrera_id, piloto_id). */
    public static class Clave implements Serializable {
        private Long carreraId;
        private Long pilotoId;

        public Clave() { }

        public Clave(Long carreraId, Long pilotoId) {
            this.carreraId = carreraId;
            this.pilotoId = pilotoId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Clave otra)) return false;
            return Objects.equals(carreraId, otra.carreraId) && Objects.equals(pilotoId, otra.pilotoId);
        }

        @Override
        public int hashCode() { return Objects.hash(carreraId, pilotoId); }
    }
}
