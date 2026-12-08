package com.racemanager.api.servidor;

import java.time.Clock;
import java.time.Instant;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Datos FICTICIOS para desarrollo y pruebas automáticas. Solo existe con los perfiles
 * {@code dev} o {@code test}; en producción no se registra aunque se configure.
 * La respuesta lo identifica con {@code fuente = FIXTURE_DESARROLLO}.
 */
@Component(FixtureEstadoServidorProvider.NOMBRE)
@Profile({ "dev", "test" })
public class FixtureEstadoServidorProvider implements EstadoServidorProvider {
    public static final String NOMBRE = "fixture";
    private final Clock reloj = Clock.systemUTC();

    @Override
    public EstadoServidor obtenerEstado(ServidorConfigurado servidor) {
        return new EstadoServidor(servidor.id(), servidor.nombre(), EstadoServidor.Disponibilidad.ONLINE,
            "Circuito de prueba", "Práctica", 3, true, EstadoServidor.TipoEvento.PRACTICA,
            servidor.liveTimingSeguro(), Instant.now(reloj), "FIXTURE_DESARROLLO");
    }
}
