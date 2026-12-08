package com.racemanager.api.circuito;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.racemanager.api.config.OpenApiConfig;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.racemanager.api.common.ConflictoException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Catálogo mínimo de circuitos para crear carreras. */
@Tag(name = "Administración: circuitos")
@SecurityRequirement(name = OpenApiConfig.BEARER)
@RestController
@RequestMapping("/api/circuitos")
public class CircuitoController {

    private final CircuitoRepository circuitos;

    public CircuitoController(CircuitoRepository circuitos) {
        this.circuitos = circuitos;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<CircuitoResponse> listar() {
        return circuitos.findByActivoTrueOrderByNombreAsc().stream().map(CircuitoResponse::desde).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional
    public CircuitoResponse crear(@Valid @RequestBody CircuitoRequest solicitud) {
        String nombre = solicitud.nombre().trim();
        if (circuitos.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe un circuito con ese nombre");
        }
        String pais = solicitud.pais() == null || solicitud.pais().isBlank() ? null : solicitud.pais().trim();
        return CircuitoResponse.desde(circuitos.save(
            new Circuito(nombre, pais, solicitud.longitudMetros(), solicitud.cantidadCurvas())));
    }

    public record CircuitoRequest(
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 80) String pais,
        @Positive @Max(100_000) Integer longitudMetros,
        @Positive @Max(500) Integer cantidadCurvas) { }

    public record CircuitoResponse(Long id, String nombre, String pais, Integer longitudMetros, Integer cantidadCurvas) {
        public static CircuitoResponse desde(Circuito c) {
            return new CircuitoResponse(c.getId(), c.getNombre(), c.getPais(), c.getLongitudMetros(), c.getCantidadCurvas());
        }
    }
}
