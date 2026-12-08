package com.racemanager.api.importacion;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Revisión del organizador antes de confirmar una importación.
 *
 * <p>Cada participante del archivo (identificado por su {@code carId}, que solo tiene sentido
 * dentro de ese archivo) se asocia explícitamente con un piloto registrado. No se asignan
 * identidades por coincidencia de nombres. La posición y los puntos son los oficiales: si la
 * posición se omite se usa el orden del archivo; los puntos los define el organizador porque
 * todavía no hay un reglamento de puntos aprobado.
 */
public record ConfirmacionRequest(@NotEmpty @Size(max = 200) List<@Valid @NotNull Asignacion> asignaciones) {

    public record Asignacion(
        @NotNull @PositiveOrZero @Max(10_000) Integer carId,
        @NotNull Long pilotoId,
        @Positive @Max(500) Integer posicion,
        @DecimalMin("0.00") @DecimalMax("9999.99") @Digits(integer = 4, fraction = 2) BigDecimal puntos) { }
}
