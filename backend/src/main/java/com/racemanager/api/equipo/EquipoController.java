package com.racemanager.api.equipo;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.racemanager.api.config.OpenApiConfig;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.racemanager.api.common.ConflictoException;
import com.racemanager.api.common.RecursoNoEncontradoException;
import com.racemanager.api.liga.LigaRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Equipos mínimos de una liga: requeridos por el esquema para registrar pilotos. */
@Tag(name = "Administración: equipos")
@SecurityRequirement(name = OpenApiConfig.BEARER)
@RestController
@RequestMapping("/api/ligas/{ligaId}/equipos")
public class EquipoController {

    private final EquipoRepository equipos;
    private final LigaRepository ligas;

    public EquipoController(EquipoRepository equipos, LigaRepository ligas) {
        this.equipos = equipos;
        this.ligas = ligas;
    }

    @GetMapping
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    public List<EquipoResponse> listar(@PathVariable("ligaId") @P("ligaId") Long ligaId) {
        return equipos.findByLigaIdOrderByNombreAsc(ligaId).stream().map(EquipoResponse::desde).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    @Transactional
    public EquipoResponse crear(@PathVariable("ligaId") @P("ligaId") Long ligaId,
            @Valid @RequestBody EquipoRequest solicitud) {
        if (!ligas.existsById(ligaId)) {
            throw new RecursoNoEncontradoException("Liga no encontrada");
        }
        String nombre = solicitud.nombre().trim();
        if (equipos.existsByLigaIdAndNombreIgnoreCase(ligaId, nombre)) {
            throw new ConflictoException("Ya existe un equipo con ese nombre en la liga");
        }
        return EquipoResponse.desde(equipos.save(new Equipo(ligaId, nombre)));
    }

    public record EquipoRequest(@NotBlank @Size(max = 120) String nombre) { }

    public record EquipoResponse(Long id, String nombre) {
        static EquipoResponse desde(Equipo e) { return new EquipoResponse(e.getId(), e.getNombre()); }
    }
}
