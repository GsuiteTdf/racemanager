package com.racemanager.api.piloto;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.racemanager.api.config.OpenApiConfig;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
import com.racemanager.api.common.SolicitudInvalidaException;
import com.racemanager.api.equipo.Equipo;
import com.racemanager.api.equipo.EquipoRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Alta y listado de pilotos de una liga (gestión). La vista pública está en /api/public. */
@Tag(name = "Administración: pilotos")
@SecurityRequirement(name = OpenApiConfig.BEARER)
@RestController
@RequestMapping("/api/ligas/{ligaId}/pilotos")
public class PilotoController {

    private final PilotoRepository pilotos;
    private final EquipoRepository equipos;

    public PilotoController(PilotoRepository pilotos, EquipoRepository equipos) {
        this.pilotos = pilotos;
        this.equipos = equipos;
    }

    @GetMapping
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    @Transactional(readOnly = true)
    public List<PilotoResponse> listar(@PathVariable("ligaId") @P("ligaId") Long ligaId) {
        Map<Long, String> nombresEquipo = equipos.findByLigaIdOrderByNombreAsc(ligaId).stream()
            .collect(Collectors.toMap(Equipo::getId, Equipo::getNombre, (a, b) -> a));
        return pilotos.findByLigaId(ligaId).stream()
            .map(p -> PilotoResponse.desde(p, nombresEquipo.get(p.getEquipoId())))
            .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    @Transactional
    public PilotoResponse crear(@PathVariable("ligaId") @P("ligaId") Long ligaId,
            @Valid @RequestBody PilotoRequest solicitud) {
        Equipo equipo = equipos.findByIdAndLigaId(solicitud.equipoId(), ligaId)
            .orElseThrow(() -> new SolicitudInvalidaException("El equipo indicado no pertenece a la liga"));
        String nickname = solicitud.nickname().trim();
        if (pilotos.existsByEquipoIdAndNicknameIgnoreCase(equipo.getId(), nickname)) {
            throw new ConflictoException("Ya existe un piloto con ese nickname en el equipo");
        }
        Piloto piloto = pilotos.save(new Piloto(equipo.getId(), solicitud.nombre().trim(), nickname));
        return PilotoResponse.desde(piloto, equipo.getNombre());
    }

    public record PilotoRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 80) String nickname,
        @NotNull Long equipoId) { }

    public record PilotoResponse(Long id, String nombre, String nickname, Long equipoId, String equipo) {
        static PilotoResponse desde(Piloto p, String equipo) {
            return new PilotoResponse(p.getId(), p.getNombre(), p.getNickname(), p.getEquipoId(), equipo);
        }
    }
}
