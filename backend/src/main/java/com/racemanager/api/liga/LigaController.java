package com.racemanager.api.liga;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.racemanager.api.auth.UsuarioAutenticado;
import com.racemanager.api.common.RecursoNoEncontradoException;
import com.racemanager.api.usuario.Rol;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Alta y consulta de ligas/campeonatos para la gestión (Manager / Admin).
 * Quien crea la liga queda como su Manager: es la base del aislamiento entre ligas.
 */
@Tag(name = "Administración: campeonatos")
@SecurityRequirement(name = OpenApiConfig.BEARER)
@RestController
@RequestMapping("/api/ligas")
public class LigaController {

	private final LigaRepository ligaRepository;

	public LigaController(LigaRepository ligaRepository) {
		this.ligaRepository = ligaRepository;
	}

	/** ADMIN ve todas las ligas; MANAGER solo las propias. */
	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
	public List<LigaResponse> listar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
		List<Liga> ligas = usuario.tieneRol(Rol.ADMIN)
			? ligaRepository.findAllByOrderByNombreAsc()
			: ligaRepository.findByManagerIdOrderByNombreAsc(usuario.id());
		return ligas.stream().map(LigaResponse::desde).toList();
	}

	@GetMapping("/{ligaId}")
	@PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
	public LigaResponse obtener(@PathVariable("ligaId") @P("ligaId") Long ligaId) {
		return ligaRepository.findById(ligaId)
			.map(LigaResponse::desde)
			.orElseThrow(() -> new RecursoNoEncontradoException("Liga no encontrada"));
	}

	/** Alta de liga o campeonato. El usuario autenticado queda como Manager responsable. */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
	public LigaResponse crear(@Valid @RequestBody LigaRequest solicitud,
			@AuthenticationPrincipal UsuarioAutenticado usuario) {
		Liga liga = new Liga(solicitud.nombre().trim(), limpiar(solicitud.temporada()), usuario.id());
		liga.setDescripcion(limpiar(solicitud.descripcion()));
		return LigaResponse.desde(ligaRepository.save(liga));
	}

	private static String limpiar(String texto) {
		return texto == null || texto.isBlank() ? null : texto.trim();
	}

	public record LigaRequest(
			@NotBlank @Size(max = 150) String nombre,
			@Size(max = 2000) String descripcion,
			@Size(max = 40) String temporada) {
	}
}
