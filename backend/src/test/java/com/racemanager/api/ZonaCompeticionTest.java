package com.racemanager.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DateTimeException;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

class ZonaCompeticionTest {

    @Test
    void sinVariableUsaLaZonaDeArgentina() {
        assertThat(RacemanagerApiApplication.zonaCompeticion(null))
            .isEqualTo(ZoneId.of("America/Argentina/Buenos_Aires"));
        assertThat(RacemanagerApiApplication.zonaCompeticion("  "))
            .isEqualTo(ZoneId.of("America/Argentina/Buenos_Aires"));
    }

    @Test
    void respetaLaZonaConfigurada() {
        assertThat(RacemanagerApiApplication.zonaCompeticion(" Europe/Madrid ")).isEqualTo(ZoneId.of("Europe/Madrid"));
    }

    @Test
    void unaZonaInvalidaImpideArrancar() {
        assertThatThrownBy(() -> RacemanagerApiApplication.zonaCompeticion("Marte/Olimpo"))
            .isInstanceOf(DateTimeException.class);
    }
}
