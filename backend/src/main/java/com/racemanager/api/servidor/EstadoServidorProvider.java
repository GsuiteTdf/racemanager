package com.racemanager.api.servidor;

/**
 * Fuente del estado de un servidor. Permite reemplazar el origen de los datos (endpoint real
 * del servidor de Assetto Corsa, herramienta de terceros, fixtures de desarrollo) sin modificar
 * el resto de RaceManager.
 *
 * <p>Una implementación HTTP real debe usar timeout corto, no propagar excepciones (devolver
 * NO_DISPONIBLE u OFFLINE) y consultar solo la URL configurada en {@link ServidorConfigurado}.
 */
public interface EstadoServidorProvider {
    EstadoServidor obtenerEstado(ServidorConfigurado servidor);
}
