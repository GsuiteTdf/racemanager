package com.racemanager.api.carrera;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.racemanager.api.config.OpenApiConfig;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.racemanager.api.auth.UsuarioAutenticado;
import com.racemanager.api.carrera.CarreraDtos.CarreraDetalle;
import com.racemanager.api.carrera.CarreraDtos.CarreraRequest;
import com.racemanager.api.carrera.CarreraDtos.CarreraResumen;
import com.racemanager.api.carrera.CarreraDtos.ParticipantesRequest;

import jakarta.validation.Valid;

/** Gestión de carreras de una liga. Requiere ser ADMIN o el Manager de esa liga. */
@Tag(name = "Administración: carreras y publicación")
@SecurityRequirement(name = OpenApiConfig.BEARER)
@RestController
@RequestMapping("/api/ligas/{ligaId}/carreras")
public class CarreraController {

    private final CarreraService servicio;

    public CarreraController(CarreraService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    public CarreraDetalle crear(@PathVariable("ligaId") @P("ligaId") Long ligaId,
            @Valid @RequestBody CarreraRequest solicitud) {
        return servicio.crear(ligaId, solicitud);
    }

    @GetMapping
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    public List<CarreraResumen> listar(@PathVariable("ligaId") @P("ligaId") Long ligaId) {
        return servicio.listar(ligaId);
    }

    @GetMapping("/{carreraId}")
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    public CarreraDetalle obtener(@PathVariable("ligaId") @P("ligaId") Long ligaId,
            @PathVariable("carreraId") Long carreraId) {
        return servicio.obtener(ligaId, carreraId);
    }

    @PutMapping("/{carreraId}/participantes")
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    public CarreraDetalle participantes(@PathVariable("ligaId") @P("ligaId") Long ligaId,
            @PathVariable("carreraId") Long carreraId,
            @Valid @RequestBody ParticipantesRequest solicitud) {
        return servicio.definirParticipantes(ligaId, carreraId, solicitud.pilotoIds());
    }

    @PostMapping("/{carreraId}/publicar")
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    public CarreraDetalle publicar(@PathVariable("ligaId") @P("ligaId") Long ligaId,
            @PathVariable("carreraId") Long carreraId,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return servicio.publicar(ligaId, carreraId, usuario.id());
    }
}
