package com.racemanager.api.servidor;

import java.net.URI;
import java.util.Locale;

/**
 * Servidor declarado por el organizador en la configuración del backend (fuente confiable).
 * Los usuarios públicos nunca envían URLs: así se evita que el backend haga solicitudes a
 * destinos arbitrarios (SSRF).
 *
 * @param urlEstado     endpoint de estado que usará el adaptador HTTP cuando exista (opcional)
 * @param urlLiveTiming enlace público de live timing (opcional, solo http/https)
 */
public record ServidorConfigurado(String id, String nombre, String urlEstado, String urlLiveTiming) {

    /** Devuelve el enlace de live timing solo si es http(s); evita esquemas como javascript:. */
    public String liveTimingSeguro() {
        if (urlLiveTiming == null || urlLiveTiming.isBlank()) return null;
        try {
            URI uri = URI.create(urlLiveTiming.trim());
            String esquema = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            return (esquema.equals("https") || esquema.equals("http")) && uri.getHost() != null ? uri.toString() : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
