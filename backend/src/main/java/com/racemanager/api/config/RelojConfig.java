package com.racemanager.api.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Reloj de la competencia para generar {@code LocalDateTime} (importación, revisión, publicación y
 * cálculo de la "próxima fecha").
 *
 * <p>Usa la zona de la JVM, que {@code RacemanagerApiApplication} fija desde ZONA_HORARIA. Es la misma
 * zona con la que el conector MySQL convierte las fechas guardadas en UTC, de modo que
 * {@code carrera.fecha_hora}, "ahora" y los momentos de auditoría comparten referencia. Un reloj UTC
 * fijo desfasaba esos valores en la diferencia horaria (3 h en Argentina).
 */
@Configuration
public class RelojConfig {

    @Bean
    Clock relojCompeticion() {
        return Clock.systemDefaultZone();
    }
}
