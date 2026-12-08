package com.racemanager.api.common;

/** La operación no es válida en el estado actual del recurso (HTTP 409). */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) { super(mensaje); }
}
