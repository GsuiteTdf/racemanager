package com.racemanager.api.publico;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Contratos de la API pública (solo lectura). No incluyen emails, hashes, identificadores
 * externos del simulador ni datos administrativos. Los resultados y estadísticas provienen
 * exclusivamente de carreras PUBLICADA.
 */
public final class PublicoDtos {
    private PublicoDtos() { }

    /** Estado visible de una fecha. CARGADA se muestra como EN_REVISION, sin resultados. */
    public enum EstadoFecha { PROGRAMADA, EN_REVISION, PUBLICADA, CANCELADA }

    public record CampeonatoResumen(Long id, String nombre, String temporada, String descripcion,
                                    int totalFechas, int fechasPublicadas, FechaPublica proximaFecha) { }

    public record FechaPublica(Long id, int ronda, String nombre, String circuito, LocalDateTime fechaHora,
                               EstadoFecha estado) { }

    public record PosicionCampeonato(int posicion, Long pilotoId, String piloto, String nombre, String equipo,
                                     BigDecimal puntos, BigDecimal diferencia, int carreras, int victorias,
                                     int podios) { }

    public record PilotoPublico(Long id, String nickname, String nombre, String equipo, Long campeonatoId,
                                String campeonato, Integer posicion, BigDecimal puntos) { }

    public record ResultadoReciente(Long carreraId, String carrera, String circuito, LocalDateTime fechaHora,
                                    String sesion, Integer posicion, BigDecimal puntos, Long mejorVueltaMs) { }

    public record PilotoDetalle(Long id, String nickname, String nombre, String equipo, Long campeonatoId,
                                String campeonato, Integer posicion, BigDecimal puntos, int carrerasDisputadas,
                                int victorias, int podios, Long mejorVueltaMs,
                                List<ResultadoReciente> resultadosRecientes) { }

    public record FilaResultado(Integer posicion, Long pilotoId, String piloto, String equipo,
                                Integer vueltas, Long tiempoTotalMs, Long mejorVueltaMs, BigDecimal puntos) { }

    public record SesionResultados(String tipo, String nombre, List<FilaResultado> resultados) { }

    public record CarreraResultados(Long id, Long campeonatoId, String campeonato, String nombre, String circuito,
                                    LocalDateTime fechaHora, LocalDateTime publicadaEn,
                                    List<SesionResultados> sesiones) { }
}
