package com.racemanager.api.servidor;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuración de servidores (prefijo {@code racemanager.servidores}).
 *
 * <pre>
 * racemanager.servidores.proveedor=no-disponible
 * racemanager.servidores.lista[0].id=principal
 * racemanager.servidores.lista[0].nombre=Servidor principal
 * racemanager.servidores.lista[0].url-live-timing=https://ejemplo.org/live
 * </pre>
 */
@ConfigurationProperties(prefix = "racemanager.servidores")
public record ServidoresProperties(
    @DefaultValue(NoDisponibleEstadoServidorProvider.NOMBRE) String proveedor,
    @DefaultValue("15s") Duration cache,
    List<ServidorConfigurado> lista) {

    /** Servidores bien declarados (con id y nombre); los incompletos se ignoran. */
    public List<ServidorConfigurado> listaSegura() {
        if (lista == null) return List.of();
        return lista.stream()
            .filter(s -> s != null && s.id() != null && !s.id().isBlank() && s.nombre() != null && !s.nombre().isBlank())
            .toList();
    }
}
