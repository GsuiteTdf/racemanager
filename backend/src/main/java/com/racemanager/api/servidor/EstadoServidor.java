package com.racemanager.api.servidor;

import java.time.Instant;

/**
 * Estado público de un servidor de Assetto Corsa, en un formato neutral propio de RaceManager
 * (no acoplado al formato de ninguna herramienta externa).
 *
 * @param disponibilidad ONLINE, OFFLINE o NO_DISPONIBLE (sin fuente de datos o sin respuesta)
 * @param fuente         origen del dato: NO_CONFIGURADA, FIXTURE_DESARROLLO o el adaptador real
 */
public record EstadoServidor(
    String id,
    String nombre,
    Disponibilidad disponibilidad,
    String circuito,
    String sesionActual,
    Integer pilotosConectados,
    Boolean eventoEnCurso,
    TipoEvento tipoEvento,
    String liveTimingUrl,
    Instant actualizadoEn,
    String fuente) {

    public enum Disponibilidad { ONLINE, OFFLINE, NO_DISPONIBLE }

    public enum TipoEvento { PRACTICA, CAMPEONATO, FIN_DE_SEMANA, OTRO }

    /** Estado honesto cuando no hay datos reales: nunca se inventa un estado ONLINE. */
    public static EstadoServidor noDisponible(ServidorConfigurado servidor, String fuente, Instant momento) {
        return new EstadoServidor(servidor.id(), servidor.nombre(), Disponibilidad.NO_DISPONIBLE,
            null, null, null, null, null, servidor.liveTimingSeguro(), momento, fuente);
    }
}
