package com.racemanager.api.carrera;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** DTOs de la API de gestión de carreras (separados de las entidades JPA). */
public final class CarreraDtos {
    private CarreraDtos() { }

    public record CarreraRequest(
        @NotBlank @Size(max = 150) String nombre,
        @NotNull Long circuitoId,
        @NotNull LocalDateTime fechaHora,
        @Size(max = 2000) String notas) { }

    public record ParticipantesRequest(@NotNull @Size(max = 200) List<@NotNull Long> pilotoIds) { }

    public record CarreraResumen(Long id, String nombre, Long circuitoId, String circuito,
                                 LocalDateTime fechaHora, String estado) { }

    public record Participante(Long pilotoId, String nombre, String nickname, String equipo) { }

    public record ImportacionResumen(Long id, String nombreArchivo, String estado, LocalDateTime procesadoEn) { }

    public record CarreraDetalle(Long id, Long ligaId, String nombre, Long circuitoId, String circuito,
                                 LocalDateTime fechaHora, String estado, String notas, LocalDateTime publicadaEn,
                                 List<Participante> participantes, List<ImportacionResumen> importaciones) { }
}
