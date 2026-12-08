package com.racemanager.api.importacion;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.racemanager.api.config.OpenApiConfig;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.racemanager.api.auth.UsuarioAutenticado;
import com.racemanager.api.importacion.ImportacionCarreraService.ImportacionVista;

import jakarta.validation.Valid;

/**
 * Importación de resultados: carga (PROCESADA, con vista previa), revisión del organizador
 * (confirmar o rechazar). Confirmar deja la carrera CARGADA; la publicación es un paso aparte.
 */
@Tag(name = "Administración: importación de resultados")
@SecurityRequirement(name = OpenApiConfig.BEARER)
@RestController
@RequestMapping("/api/ligas/{ligaId}/carreras/{carreraId}/importaciones")
public class ImportacionCarreraController {
    private final ImportacionCarreraService servicio;
    private final ConfirmacionImportacionService revision;

    public ImportacionCarreraController(ImportacionCarreraService servicio,
            ConfirmacionImportacionService revision) {
        this.servicio = servicio;
        this.revision = revision;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    public ImportacionVista cargar(@PathVariable("ligaId") @P("ligaId") Long ligaId,
            @PathVariable("carreraId") Long carreraId,
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestPart("archivo") MultipartFile archivo) {
        return servicio.cargar(ligaId, carreraId, usuario.id(), archivo);
    }

    @GetMapping("/{importacionId}")
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    public ImportacionVista obtener(@PathVariable("ligaId") @P("ligaId") Long ligaId,
            @PathVariable("carreraId") Long carreraId,
            @PathVariable("importacionId") Long importacionId) {
        return servicio.obtener(ligaId, carreraId, importacionId);
    }

    @PostMapping("/{importacionId}/confirmar")
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    public ImportacionVista confirmar(@PathVariable("ligaId") @P("ligaId") Long ligaId,
            @PathVariable("carreraId") Long carreraId,
            @PathVariable("importacionId") Long importacionId,
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody ConfirmacionRequest solicitud) {
        return revision.confirmar(ligaId, carreraId, importacionId, usuario.id(), solicitud);
    }

    @PostMapping("/{importacionId}/rechazar")
    @PreAuthorize("@ligaAccess.puedeGestionar(authentication, #ligaId)")
    public ImportacionVista rechazar(@PathVariable("ligaId") @P("ligaId") Long ligaId,
            @PathVariable("carreraId") Long carreraId,
            @PathVariable("importacionId") Long importacionId,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return revision.rechazar(ligaId, carreraId, importacionId, usuario.id());
    }
}
