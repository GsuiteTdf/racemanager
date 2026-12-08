package com.racemanager.api;

import java.time.ZoneId;
import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RacemanagerApiApplication {

	/** Zona horaria de la competencia si no se define ZONA_HORARIA. */
	static final String ZONA_POR_DEFECTO = "America/Argentina/Buenos_Aires";

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone(zonaCompeticion(System.getenv("ZONA_HORARIA"))));
		SpringApplication.run(RacemanagerApiApplication.class, args);
	}

	/**
	 * La base guarda las fechas en UTC ({@code serverTimezone=UTC}) y el conector las convierte a la
	 * zona de la JVM. Fijar esa zona hace que las fechas de carrera se lean igual en desarrollo y en
	 * producción (donde la JVM suele correr en UTC).
	 */
	static ZoneId zonaCompeticion(String valor) {
		return ZoneId.of(valor == null || valor.isBlank() ? ZONA_POR_DEFECTO : valor.trim());
	}

}
