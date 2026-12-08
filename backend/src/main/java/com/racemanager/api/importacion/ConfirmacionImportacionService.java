package com.racemanager.api.importacion;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.racemanager.api.carrera.Carrera;
import com.racemanager.api.carrera.CarreraPiloto;
import com.racemanager.api.carrera.CarreraPilotoRepository;
import com.racemanager.api.carrera.CarreraRepository;
import com.racemanager.api.carrera.CarreraService;
import com.racemanager.api.common.ConflictoException;
import com.racemanager.api.common.RecursoNoEncontradoException;
import com.racemanager.api.common.SolicitudInvalidaException;
import com.racemanager.api.importacion.ImportacionCarreraService.ImportacionVista;
import com.racemanager.api.sesion.ResultadoSesion;
import com.racemanager.api.sesion.ResultadoSesionRepository;
import com.racemanager.api.sesion.Sesion;
import com.racemanager.api.sesion.SesionRepository;
import com.racemanager.api.sesion.Vuelta;
import com.racemanager.api.sesion.VueltaRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Revisión de una importación PROCESADA: confirmación transaccional o rechazo.
 *
 * <p>La confirmación crea sesión, resultados y vueltas, marca la importación CONFIRMADA y pasa
 * la carrera a CARGADA en una única transacción: si cualquier paso falla no queda nada escrito.
 * Confirmar no publica: la publicación es un paso posterior y explícito.
 */
@Service
public class ConfirmacionImportacionService {

    private final CarreraService carreraService;
    private final CarreraRepository carreras;
    private final CarreraPilotoRepository participantes;
    private final ImportacionCarreraRepository importaciones;
    private final SesionRepository sesiones;
    private final ResultadoSesionRepository resultados;
    private final VueltaRepository vueltas;
    private final ImportacionCarreraService importacionService;
    private final JsonMapper mapper;
    private final Clock reloj;

    public ConfirmacionImportacionService(CarreraService carreraService, CarreraRepository carreras,
            CarreraPilotoRepository participantes, ImportacionCarreraRepository importaciones,
            SesionRepository sesiones, ResultadoSesionRepository resultados, VueltaRepository vueltas,
            ImportacionCarreraService importacionService, JsonMapper mapper, Clock reloj) {
        this.carreraService = carreraService;
        this.carreras = carreras;
        this.participantes = participantes;
        this.importaciones = importaciones;
        this.sesiones = sesiones;
        this.resultados = resultados;
        this.vueltas = vueltas;
        this.importacionService = importacionService;
        this.mapper = mapper;
        this.reloj = reloj;
    }

    @Transactional
    public ImportacionVista confirmar(Long ligaId, Long carreraId, Long importacionId, Long usuarioId,
            ConfirmacionRequest solicitud) {
        Carrera carrera = carreraService.buscar(ligaId, carreraId);
        if (carrera.getEstado() != Carrera.Estado.PROGRAMADA) {
            throw new ConflictoException("Solo se confirman resultados de una carrera PROGRAMADA");
        }
        ImportacionCarrera importacion = buscarProcesada(carreraId, importacionId);
        if (importaciones.countByCarreraIdAndEstado(carreraId, ImportacionCarrera.Estado.CONFIRMADA) > 0) {
            throw new ConflictoException("La carrera ya tiene una importación confirmada");
        }
        ResultadoParseado resultado = leer(importacion);
        Map<Integer, ConfirmacionRequest.Asignacion> porCarId = validarAsignaciones(carreraId, resultado, solicitud);

        int orden = sesiones.findByCarreraIdOrderByOrdenAsc(carreraId).size() + 1;
        Sesion.Tipo tipo = tipoSesion(resultado.tipoSesion());
        Sesion sesion = sesiones.save(new Sesion(carreraId, tipo, nombreSesion(tipo), orden));

        for (ResultadoParseado.Participante p : resultado.participantes()) {
            ConfirmacionRequest.Asignacion a = porCarId.get(p.carId());
            int posicion = a.posicion() != null ? a.posicion() : p.ordenEnArchivo();
            List<ResultadoParseado.Vuelta> lista = p.vueltas() == null ? List.of() : p.vueltas();
            ResultadoSesion fila = resultados.save(new ResultadoSesion(sesion.getId(), a.pilotoId(), posicion,
                lista.size(), p.tiempoTotalMs(), p.mejorVueltaMs(), a.puntos()));
            for (ResultadoParseado.Vuelta v : lista) {
                List<Long> sectores = v.sectoresMs() == null ? List.of() : v.sectoresMs();
                vueltas.save(new Vuelta(fila.getId(), v.numero(), v.tiempoMs(),
                    sector(sectores, 0), sector(sectores, 1), sector(sectores, 2), v.cortes() == 0));
            }
        }

        LocalDateTime ahora = LocalDateTime.now(reloj);
        importacion.confirmar(usuarioId, ahora);
        importaciones.save(importacion);
        carrera.setEstado(Carrera.Estado.CARGADA);
        carreras.save(carrera);
        // Fuerza las restricciones de la base dentro de la transacción (rollback completo si fallan).
        importaciones.flush();
        return importacionService.obtener(ligaId, carreraId, importacionId);
    }

    @Transactional
    public ImportacionVista rechazar(Long ligaId, Long carreraId, Long importacionId, Long usuarioId) {
        carreraService.buscar(ligaId, carreraId);
        ImportacionCarrera importacion = buscarProcesada(carreraId, importacionId);
        importacion.rechazar(usuarioId, LocalDateTime.now(reloj));
        importaciones.saveAndFlush(importacion);
        return importacionService.obtener(ligaId, carreraId, importacionId);
    }

    private ImportacionCarrera buscarProcesada(Long carreraId, Long importacionId) {
        ImportacionCarrera importacion = importaciones.findByIdAndCarreraId(importacionId, carreraId)
            .orElseThrow(() -> new RecursoNoEncontradoException("Importación no encontrada"));
        if (importacion.getEstado() != ImportacionCarrera.Estado.PROCESADA) {
            throw new ConflictoException("La importación ya fue revisada (" + importacion.getEstado() + ")");
        }
        return importacion;
    }

    private ResultadoParseado leer(ImportacionCarrera importacion) {
        try {
            return mapper.readValue(importacion.getDetalleJson(), ResultadoParseado.class);
        } catch (JacksonException ex) {
            throw new IllegalStateException("Detalle de importación ilegible", ex);
        }
    }

    /** Cada carId del archivo debe asociarse a un participante inscripto, sin repeticiones. */
    private Map<Integer, ConfirmacionRequest.Asignacion> validarAsignaciones(Long carreraId,
            ResultadoParseado resultado, ConfirmacionRequest solicitud) {
        Set<Long> inscriptos = new HashSet<>();
        for (CarreraPiloto cp : participantes.findByCarreraId(carreraId)) {
            inscriptos.add(cp.getPilotoId());
        }
        if (inscriptos.isEmpty()) {
            throw new SolicitudInvalidaException("Registrá los participantes de la carrera antes de confirmar");
        }
        Set<Integer> carIds = new HashSet<>();
        for (ResultadoParseado.Participante p : resultado.participantes()) {
            carIds.add(p.carId());
        }
        Map<Integer, ConfirmacionRequest.Asignacion> porCarId = new HashMap<>();
        Set<Long> pilotosUsados = new HashSet<>();
        Set<Integer> posiciones = new HashSet<>();
        for (ConfirmacionRequest.Asignacion a : solicitud.asignaciones()) {
            if (!carIds.contains(a.carId())) {
                throw new SolicitudInvalidaException("El CarId " + a.carId() + " no existe en el archivo");
            }
            if (porCarId.put(a.carId(), a) != null) {
                throw new SolicitudInvalidaException("El CarId " + a.carId() + " está asignado más de una vez");
            }
            if (!inscriptos.contains(a.pilotoId())) {
                throw new SolicitudInvalidaException("El piloto " + a.pilotoId() + " no está inscripto en la carrera");
            }
            if (!pilotosUsados.add(a.pilotoId())) {
                throw new SolicitudInvalidaException("El piloto " + a.pilotoId() + " está asignado a más de un CarId");
            }
        }
        if (!porCarId.keySet().equals(carIds)) {
            throw new SolicitudInvalidaException("Asigná un piloto a cada participante del archivo");
        }
        for (ResultadoParseado.Participante p : resultado.participantes()) {
            ConfirmacionRequest.Asignacion a = porCarId.get(p.carId());
            int posicion = a.posicion() != null ? a.posicion() : p.ordenEnArchivo();
            if (!posiciones.add(posicion)) {
                throw new SolicitudInvalidaException("La posición " + posicion + " está repetida");
            }
        }
        return porCarId;
    }

    /** El parser usa -1 para sectores ausentes; en la base se guardan como NULL. */
    private static Long sector(List<Long> sectores, int indice) {
        if (indice >= sectores.size()) return null;
        Long valor = sectores.get(indice);
        return valor == null || valor <= 0 ? null : valor;
    }

    static Sesion.Tipo tipoSesion(String tipoArchivo) {
        String tipo = tipoArchivo == null ? "" : tipoArchivo.toUpperCase(Locale.ROOT);
        return switch (tipo) {
            case "RACE" -> Sesion.Tipo.CARRERA;
            case "QUALIFY" -> Sesion.Tipo.CLASIFICACION;
            case "PRACTICE" -> Sesion.Tipo.PRACTICA;
            default -> throw new SolicitudInvalidaException("Tipo de sesión no admitido: " + tipoArchivo);
        };
    }

    private static String nombreSesion(Sesion.Tipo tipo) {
        return switch (tipo) {
            case CARRERA -> "Carrera";
            case CLASIFICACION -> "Clasificación";
            case PRACTICA -> "Práctica";
        };
    }
}
