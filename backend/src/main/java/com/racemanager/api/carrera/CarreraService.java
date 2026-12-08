package com.racemanager.api.carrera;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.racemanager.api.carrera.CarreraDtos.CarreraDetalle;
import com.racemanager.api.carrera.CarreraDtos.CarreraRequest;
import com.racemanager.api.carrera.CarreraDtos.CarreraResumen;
import com.racemanager.api.carrera.CarreraDtos.ImportacionResumen;
import com.racemanager.api.carrera.CarreraDtos.Participante;
import com.racemanager.api.circuito.Circuito;
import com.racemanager.api.circuito.CircuitoRepository;
import com.racemanager.api.common.ConflictoException;
import com.racemanager.api.common.RecursoNoEncontradoException;
import com.racemanager.api.common.SolicitudInvalidaException;
import com.racemanager.api.equipo.Equipo;
import com.racemanager.api.equipo.EquipoRepository;
import com.racemanager.api.importacion.ImportacionCarrera;
import com.racemanager.api.importacion.ImportacionCarreraRepository;
import com.racemanager.api.liga.LigaRepository;
import com.racemanager.api.piloto.Piloto;
import com.racemanager.api.piloto.PilotoRepository;

/**
 * Gestión de carreras de una liga: alta, participantes y publicación.
 * El control de rol y pertenencia a la liga se hace en el controlador (@ligaAccess);
 * aquí se verifica además que cada recurso pertenezca a esa liga.
 */
@Service
public class CarreraService {

    private final CarreraRepository carreras;
    private final CarreraPilotoRepository participantes;
    private final CircuitoRepository circuitos;
    private final PilotoRepository pilotos;
    private final EquipoRepository equipos;
    private final LigaRepository ligas;
    private final ImportacionCarreraRepository importaciones;
    private final Clock reloj;

    public CarreraService(CarreraRepository carreras, CarreraPilotoRepository participantes,
            CircuitoRepository circuitos, PilotoRepository pilotos, EquipoRepository equipos,
            LigaRepository ligas, ImportacionCarreraRepository importaciones, Clock reloj) {
        this.carreras = carreras;
        this.participantes = participantes;
        this.circuitos = circuitos;
        this.pilotos = pilotos;
        this.equipos = equipos;
        this.ligas = ligas;
        this.importaciones = importaciones;
        this.reloj = reloj;
    }

    @Transactional
    public CarreraDetalle crear(Long ligaId, CarreraRequest solicitud) {
        if (!ligas.existsById(ligaId)) {
            throw new RecursoNoEncontradoException("Liga no encontrada");
        }
        if (!circuitos.existsById(solicitud.circuitoId())) {
            throw new SolicitudInvalidaException("El circuito indicado no existe");
        }
        Carrera carrera = new Carrera(ligaId, solicitud.circuitoId(), solicitud.nombre().trim(), solicitud.fechaHora());
        carrera.setNotas(solicitud.notas() == null || solicitud.notas().isBlank() ? null : solicitud.notas().trim());
        return detalle(carreras.save(carrera));
    }

    @Transactional(readOnly = true)
    public List<CarreraResumen> listar(Long ligaId) {
        Map<Long, String> nombresCircuito = circuitos.findAll().stream()
            .collect(Collectors.toMap(Circuito::getId, Circuito::getNombre, (a, b) -> a));
        return carreras.findByLigaIdOrderByFechaHoraAsc(ligaId).stream()
            .map(c -> new CarreraResumen(c.getId(), c.getNombre(), c.getCircuitoId(),
                nombresCircuito.get(c.getCircuitoId()), c.getFechaHora(), c.getEstado().name()))
            .toList();
    }

    @Transactional(readOnly = true)
    public CarreraDetalle obtener(Long ligaId, Long carreraId) {
        return detalle(buscar(ligaId, carreraId));
    }

    /** Reemplaza la lista de participantes. Solo mientras la carrera esté PROGRAMADA. */
    @Transactional
    public CarreraDetalle definirParticipantes(Long ligaId, Long carreraId, List<Long> pilotoIds) {
        Carrera carrera = buscar(ligaId, carreraId);
        if (carrera.getEstado() != Carrera.Estado.PROGRAMADA) {
            throw new ConflictoException("Los participantes solo se modifican mientras la carrera está PROGRAMADA");
        }
        Set<Long> ids = new LinkedHashSet<>(pilotoIds);
        if (ids.size() != pilotoIds.size()) {
            throw new SolicitudInvalidaException("La lista de participantes tiene pilotos repetidos");
        }
        if (!ids.isEmpty() && pilotos.findByIdInAndLigaId(ids, ligaId).size() != ids.size()) {
            throw new SolicitudInvalidaException("Todos los participantes deben ser pilotos de la liga");
        }
        participantes.eliminarDeCarrera(carreraId);
        participantes.saveAll(ids.stream().map(id -> new CarreraPiloto(carreraId, id)).toList());
        return detalle(carrera);
    }

    /**
     * Publica la carrera: debe estar CARGADA y tener exactamente una importación CONFIRMADA
     * (es decir, revisada por el organizador). Registra quién y cuándo publicó.
     */
    @Transactional
    public CarreraDetalle publicar(Long ligaId, Long carreraId, Long usuarioId) {
        Carrera carrera = buscar(ligaId, carreraId);
        if (carrera.getEstado() != Carrera.Estado.CARGADA) {
            throw new ConflictoException("Solo se puede publicar una carrera CARGADA (con resultados confirmados)");
        }
        long confirmadas = importaciones.countByCarreraIdAndEstado(carreraId, ImportacionCarrera.Estado.CONFIRMADA);
        if (confirmadas != 1) {
            throw new ConflictoException("La carrera debe tener exactamente una importación CONFIRMADA");
        }
        carrera.publicar(usuarioId, LocalDateTime.now(reloj));
        return detalle(carreras.saveAndFlush(carrera));
    }

    /** Carrera de la liga indicada; una carrera de otra liga se trata como acceso prohibido. */
    public Carrera buscar(Long ligaId, Long carreraId) {
        Carrera carrera = carreras.findById(carreraId)
            .orElseThrow(() -> new RecursoNoEncontradoException("Carrera no encontrada"));
        if (!carrera.getLigaId().equals(ligaId)) {
            throw new AccessDeniedException("La carrera no pertenece a la liga indicada");
        }
        return carrera;
    }

    private CarreraDetalle detalle(Carrera c) {
        String circuito = circuitos.findById(c.getCircuitoId()).map(Circuito::getNombre).orElse(null);
        List<Long> ids = participantes.findByCarreraId(c.getId()).stream().map(CarreraPiloto::getPilotoId).toList();
        List<Piloto> lista = ids.isEmpty() ? List.of() : pilotos.findByIdIn(ids);
        Map<Long, String> nombresEquipo = lista.isEmpty() ? Map.of()
            : equipos.findByIdIn(lista.stream().map(Piloto::getEquipoId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(Equipo::getId, Equipo::getNombre, (a, b) -> a));
        List<Participante> inscriptos = lista.stream()
            .sorted((a, b) -> a.getNickname().compareToIgnoreCase(b.getNickname()))
            .map(p -> new Participante(p.getId(), p.getNombre(), p.getNickname(), nombresEquipo.get(p.getEquipoId())))
            .toList();
        List<ImportacionResumen> cargas = importaciones.findByCarreraIdOrderByIdDesc(c.getId()).stream()
            .map(i -> new ImportacionResumen(i.getId(), i.getNombreArchivo(), i.getEstado().name(), i.getProcesadoEn()))
            .toList();
        return new CarreraDetalle(c.getId(), c.getLigaId(), c.getNombre(), c.getCircuitoId(), circuito,
            c.getFechaHora(), c.getEstado().name(), c.getNotas(), c.getPublicadaEn(), inscriptos, cargas);
    }
}
