package com.racemanager.api.common;

/** Datos sintácticamente válidos que no cumplen una regla de negocio (HTTP 400). */
public class SolicitudInvalidaException extends RuntimeException {
    public SolicitudInvalidaException(String mensaje) { super(mensaje); }
}
