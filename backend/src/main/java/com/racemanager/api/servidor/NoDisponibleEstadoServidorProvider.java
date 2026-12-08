package com.racemanager.api.servidor;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Component;

/**
 * Proveedor por defecto mientras no se conozca el endpoint real del servidor de Assetto Corsa:
 * informa NO_DISPONIBLE. No presenta datos ficticios como reales.
 */
@Component(NoDisponibleEstadoServidorProvider.NOMBRE)
public class NoDisponibleEstadoServidorProvider implements EstadoServidorProvider {
    public static final String NOMBRE = "no-disponible";
    private final Clock reloj = Clock.systemUTC();

    @Override
    public EstadoServidor obtenerEstado(ServidorConfigurado servidor) {
        return EstadoServidor.noDisponible(servidor, "NO_CONFIGURADA", Instant.now(reloj));
    }
}
