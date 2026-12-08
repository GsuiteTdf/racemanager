package com.racemanager.api.publico;

import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.racemanager.api.publico.PublicoDtos.CampeonatoResumen;
import com.racemanager.api.publico.PublicoDtos.CarreraResultados;
import com.racemanager.api.publico.PublicoDtos.FechaPublica;
import com.racemanager.api.publico.PublicoDtos.PilotoDetalle;
import com.racemanager.api.publico.PublicoDtos.PilotoPublico;
import com.racemanager.api.publico.PublicoDtos.PosicionCampeonato;
import com.racemanager.api.servidor.EstadoServidor;
import com.racemanager.api.servidor.ServidorService;

/**
 * API pública de solo lectura (sin autenticación, solo GET). Ver {@code SecurityConfig}.
 * Nunca expone carreras no publicadas, emails, hashes ni identificadores del simulador.
 */
@Tag(name = "Público (solo lectura)")
@RestController
@RequestMapping("/api/public")
public class PublicoController {

    private final PublicoService servicio;
    private final ServidorService servidores;

    public PublicoController(PublicoService servicio, ServidorService servidores) {
        this.servicio = servicio;
        this.servidores = servidores;
    }

    @GetMapping("/campeonatos")
    public List<CampeonatoResumen> campeonatos() {
        return servicio.campeonatos();
    }

    @GetMapping("/campeonatos/{id}")
    public CampeonatoResumen campeonato(@PathVariable("id") Long id) {
        return servicio.campeonato(id);
    }

    @GetMapping("/campeonatos/{id}/fechas")
    public List<FechaPublica> fechas(@PathVariable("id") Long id) {
        return servicio.fechas(id);
    }

    @GetMapping("/campeonatos/{id}/posiciones")
    public List<PosicionCampeonato> posiciones(@PathVariable("id") Long id) {
        return servicio.posiciones(id);
    }

    @GetMapping("/pilotos")
    public List<PilotoPublico> pilotos(@RequestParam(name = "campeonatoId", required = false) Long campeonatoId) {
        return servicio.pilotos(campeonatoId);
    }

    @GetMapping("/pilotos/{id}")
    public PilotoDetalle piloto(@PathVariable("id") Long id) {
        return servicio.piloto(id);
    }

    @GetMapping("/carreras/{id}/resultados")
    public CarreraResultados resultados(@PathVariable("id") Long id) {
        return servicio.resultados(id);
    }

    @GetMapping("/servidores")
    public List<EstadoServidor> servidores() {
        return servidores.estados();
    }
}
