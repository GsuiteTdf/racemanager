package com.racemanager.api.publico;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.racemanager.api.carrera.Carrera;
import com.racemanager.api.carrera.CarreraRepository;
import com.racemanager.api.circuito.Circuito;
import com.racemanager.api.circuito.CircuitoRepository;
import com.racemanager.api.common.RecursoNoEncontradoException;
import com.racemanager.api.equipo.Equipo;
import com.racemanager.api.equipo.EquipoRepository;
import com.racemanager.api.liga.Liga;
import com.racemanager.api.liga.LigaRepository;
import com.racemanager.api.piloto.Piloto;
import com.racemanager.api.piloto.PilotoRepository;
import com.racemanager.api.publico.PublicoDtos.CampeonatoResumen;
import com.racemanager.api.publico.PublicoDtos.CarreraResultados;
import com.racemanager.api.publico.PublicoDtos.EstadoFecha;
import com.racemanager.api.publico.PublicoDtos.FechaPublica;
import com.racemanager.api.publico.PublicoDtos.FilaResultado;
import com.racemanager.api.publico.PublicoDtos.PilotoDetalle;
import com.racemanager.api.publico.PublicoDtos.PilotoPublico;
import com.racemanager.api.publico.PublicoDtos.PosicionCampeonato;
import com.racemanager.api.publico.PublicoDtos.ResultadoReciente;
import com.racemanager.api.publico.PublicoDtos.SesionResultados;
import com.racemanager.api.sesion.ResultadoSesion;
import com.racemanager.api.sesion.ResultadoSesionRepository;
import com.racemanager.api.sesion.Sesion;
import com.racemanager.api.sesion.SesionRepository;

/**
 * Consultas públicas de solo lectura. Toda estadística (puntos, victorias, podios, mejores
 * vueltas, resultados) se calcula únicamente con carreras PUBLICADA.
 *
 * <p>Puntos: se suman los puntos oficiales asignados por el organizador en cada resultado.
 * No hay un reglamento fijo en el código. Desempate: puntos, victorias, podios y nickname.
 */
@Service
@Transactional(readOnly = true)
public class PublicoService {

    private static final int RESULTADOS_RECIENTES = 5;

    private final LigaRepository ligas;
    private final CarreraRepository carreras;
    private final CircuitoRepository circuitos;
    private final EquipoRepository equipos;
    private final PilotoRepository pilotos;
    private final SesionRepository sesiones;
    private final ResultadoSesionRepository resultados;
    private final Clock reloj;

    public PublicoService(LigaRepository ligas, CarreraRepository carreras, CircuitoRepository circuitos,
            EquipoRepository equipos, PilotoRepository pilotos, SesionRepository sesiones,
            ResultadoSesionRepository resultados, Clock reloj) {
        this.ligas = ligas;
        this.reloj = reloj;
        this.carreras = carreras;
        this.circuitos = circuitos;
        this.equipos = equipos;
        this.pilotos = pilotos;
        this.sesiones = sesiones;
        this.resultados = resultados;
    }

    // ---------------------------------------------------------------- campeonatos

    public List<CampeonatoResumen> campeonatos() {
        return ligas.findAllByOrderByNombreAsc().stream()
            .filter(Liga::isActiva)
            .map(this::resumen)
            .toList();
    }

    public CampeonatoResumen campeonato(Long ligaId) {
        return resumen(ligaActiva(ligaId));
    }

    public List<FechaPublica> fechas(Long ligaId) {
        ligaActiva(ligaId);
        return fechasDe(carreras.findByLigaIdOrderByFechaHoraAsc(ligaId));
    }

    public List<PosicionCampeonato> posiciones(Long ligaId) {
        ligaActiva(ligaId);
        return tabla(ligaId);
    }

    // ---------------------------------------------------------------- pilotos

    public List<PilotoPublico> pilotos(Long ligaId) {
        List<Liga> lista = ligaId == null
            ? ligas.findAllByOrderByNombreAsc().stream().filter(Liga::isActiva).toList()
            : List.of(ligaActiva(ligaId));
        List<PilotoPublico> salida = new ArrayList<>();
        for (Liga liga : lista) {
            Map<Long, PosicionCampeonato> posiciones = tabla(liga.getId()).stream()
                .collect(Collectors.toMap(PosicionCampeonato::pilotoId, Function.identity()));
            Map<Long, String> nombresEquipo = nombresEquipo(liga.getId());
            for (Piloto p : pilotos.findByLigaId(liga.getId())) {
                PosicionCampeonato pos = posiciones.get(p.getId());
                salida.add(new PilotoPublico(p.getId(), p.getNickname(), p.getNombre(),
                    nombresEquipo.get(p.getEquipoId()), liga.getId(), liga.getNombre(),
                    pos == null ? null : pos.posicion(), pos == null ? BigDecimal.ZERO : pos.puntos()));
            }
        }
        return salida;
    }

    public PilotoDetalle piloto(Long pilotoId) {
        Piloto piloto = pilotos.findById(pilotoId)
            .orElseThrow(() -> new RecursoNoEncontradoException("Piloto no encontrado"));
        Equipo equipo = equipos.findById(piloto.getEquipoId())
            .orElseThrow(() -> new RecursoNoEncontradoException("Piloto no encontrado"));
        Liga liga = ligaActiva(equipo.getLigaId());

        PosicionCampeonato pos = tabla(liga.getId()).stream()
            .filter(p -> p.pilotoId().equals(pilotoId)).findFirst().orElse(null);

        Publicados datos = publicados(liga.getId());
        Map<Long, String> nombresCircuito = nombresCircuito();
        List<Fila> propias = datos.filas().stream().filter(f -> f.resultado().getPilotoId().equals(pilotoId)).toList();
        Long mejorVuelta = propias.stream().map(f -> f.resultado().getMejorVueltaMs())
            .filter(v -> v != null && v > 0).min(Long::compare).orElse(null);
        List<ResultadoReciente> recientes = propias.stream()
            .sorted(Comparator.comparing((Fila f) -> f.carrera().getFechaHora()).reversed())
            .limit(RESULTADOS_RECIENTES)
            .map(f -> new ResultadoReciente(f.carrera().getId(), f.carrera().getNombre(),
                nombresCircuito.get(f.carrera().getCircuitoId()), f.carrera().getFechaHora(),
                f.sesion().getNombre(), f.resultado().getPosicion(), f.resultado().getPuntos(),
                f.resultado().getMejorVueltaMs()))
            .toList();
        Estadistica est = estadistica(propias);
        return new PilotoDetalle(piloto.getId(), piloto.getNickname(), piloto.getNombre(), equipo.getNombre(),
            liga.getId(), liga.getNombre(), pos == null ? null : pos.posicion(),
            pos == null ? BigDecimal.ZERO : pos.puntos(), est.carreras(), est.victorias(), est.podios(),
            mejorVuelta, recientes);
    }

    // ---------------------------------------------------------------- resultados

    public CarreraResultados resultados(Long carreraId) {
        Carrera carrera = carreras.findById(carreraId)
            .filter(c -> c.getEstado() == Carrera.Estado.PUBLICADA)
            // Una carrera no publicada se responde igual que una inexistente.
            .orElseThrow(() -> new RecursoNoEncontradoException("Resultados no disponibles"));
        Liga liga = ligaActiva(carrera.getLigaId());
        Map<Long, Piloto> pilotosPorId = pilotos.findByLigaId(liga.getId()).stream()
            .collect(Collectors.toMap(Piloto::getId, Function.identity()));
        Map<Long, String> nombresEquipo = nombresEquipo(liga.getId());
        List<SesionResultados> lista = new ArrayList<>();
        for (Sesion sesion : sesiones.findByCarreraIdOrderByOrdenAsc(carreraId)) {
            List<FilaResultado> filas = resultados.findBySesionIdOrderByPosicionAsc(sesion.getId()).stream()
                .map(r -> {
                    Piloto p = pilotosPorId.get(r.getPilotoId());
                    return new FilaResultado(r.getPosicion(), r.getPilotoId(),
                        p == null ? null : p.getNickname(),
                        p == null ? null : nombresEquipo.get(p.getEquipoId()),
                        r.getVueltasCompletadas(), r.getTiempoTotalMs(), r.getMejorVueltaMs(), r.getPuntos());
                })
                .toList();
            lista.add(new SesionResultados(sesion.getTipo().name(), sesion.getNombre(), filas));
        }
        String circuito = circuitos.findById(carrera.getCircuitoId()).map(Circuito::getNombre).orElse(null);
        return new CarreraResultados(carrera.getId(), liga.getId(), liga.getNombre(), carrera.getNombre(),
            circuito, carrera.getFechaHora(), carrera.getPublicadaEn(), lista);
    }

    // ---------------------------------------------------------------- cálculo

    /** Tabla general: incluye a todos los pilotos de la liga (con 0 puntos si no sumaron). */
    List<PosicionCampeonato> tabla(Long ligaId) {
        Publicados datos = publicados(ligaId);
        Map<Long, List<Fila>> porPiloto = datos.filas().stream()
            .collect(Collectors.groupingBy(f -> f.resultado().getPilotoId()));
        Map<Long, String> nombresEquipo = nombresEquipo(ligaId);

        record Acumulado(Piloto piloto, BigDecimal puntos, Estadistica est) { }
        List<Acumulado> acumulados = new ArrayList<>();
        for (Piloto p : pilotos.findByLigaId(ligaId)) {
            List<Fila> propias = porPiloto.getOrDefault(p.getId(), List.of());
            BigDecimal puntos = propias.stream().map(f -> f.resultado().getPuntos())
                .filter(v -> v != null).reduce(BigDecimal.ZERO, BigDecimal::add);
            acumulados.add(new Acumulado(p, puntos, estadistica(propias)));
        }
        acumulados.sort(Comparator.comparing(Acumulado::puntos).reversed()
            .thenComparing(a -> a.est().victorias(), Comparator.reverseOrder())
            .thenComparing(a -> a.est().podios(), Comparator.reverseOrder())
            .thenComparing(a -> a.piloto().getNickname(), String.CASE_INSENSITIVE_ORDER));

        BigDecimal lider = acumulados.isEmpty() ? BigDecimal.ZERO : acumulados.get(0).puntos();
        List<PosicionCampeonato> tabla = new ArrayList<>();
        int posicion = 0;
        for (Acumulado a : acumulados) {
            posicion++;
            tabla.add(new PosicionCampeonato(posicion, a.piloto().getId(), a.piloto().getNickname(),
                a.piloto().getNombre(), nombresEquipo.get(a.piloto().getEquipoId()), a.puntos(),
                lider.subtract(a.puntos()), a.est().carreras(), a.est().victorias(), a.est().podios()));
        }
        return tabla;
    }

    private record Fila(Carrera carrera, Sesion sesion, ResultadoSesion resultado) { }

    private record Publicados(List<Fila> filas) { }

    private record Estadistica(int carreras, int victorias, int podios) { }

    /** Resultados de todas las sesiones de carreras PUBLICADA de la liga. */
    private Publicados publicados(Long ligaId) {
        List<Carrera> publicadas = carreras.findByLigaIdAndEstadoOrderByFechaHoraAsc(ligaId, Carrera.Estado.PUBLICADA);
        if (publicadas.isEmpty()) {
            return new Publicados(List.of());
        }
        Map<Long, Carrera> carrerasPorId = publicadas.stream()
            .collect(Collectors.toMap(Carrera::getId, Function.identity()));
        List<Sesion> lista = sesiones.findByCarreraIdIn(carrerasPorId.keySet());
        if (lista.isEmpty()) {
            return new Publicados(List.of());
        }
        Map<Long, Sesion> sesionesPorId = lista.stream().collect(Collectors.toMap(Sesion::getId, Function.identity()));
        List<Fila> filas = resultados.findBySesionIdIn(sesionesPorId.keySet()).stream()
            .map(r -> {
                Sesion s = sesionesPorId.get(r.getSesionId());
                return new Fila(carrerasPorId.get(s.getCarreraId()), s, r);
            })
            .toList();
        return new Publicados(filas);
    }

    /** Carreras disputadas (cualquier sesión); victorias y podios solo en sesiones de CARRERA. */
    private static Estadistica estadistica(List<Fila> filas) {
        Set<Long> disputadas = new HashSet<>();
        int victorias = 0;
        int podios = 0;
        for (Fila f : filas) {
            disputadas.add(f.carrera().getId());
            Integer pos = f.resultado().getPosicion();
            if (f.sesion().getTipo() == Sesion.Tipo.CARRERA && pos != null) {
                if (pos == 1) victorias++;
                if (pos <= 3) podios++;
            }
        }
        return new Estadistica(disputadas.size(), victorias, podios);
    }

    private CampeonatoResumen resumen(Liga liga) {
        List<Carrera> lista = carreras.findByLigaIdOrderByFechaHoraAsc(liga.getId());
        List<FechaPublica> fechas = fechasDe(lista);
        int publicadas = (int) lista.stream().filter(c -> c.getEstado() == Carrera.Estado.PUBLICADA).count();
        LocalDateTime ahora = LocalDateTime.now(reloj);
        FechaPublica proxima = fechas.stream()
            .filter(f -> f.estado() == EstadoFecha.PROGRAMADA && !f.fechaHora().isBefore(ahora))
            .findFirst().orElse(null);
        return new CampeonatoResumen(liga.getId(), liga.getNombre(), liga.getTemporada(), liga.getDescripcion(),
            lista.size(), publicadas, proxima);
    }

    private List<FechaPublica> fechasDe(List<Carrera> lista) {
        Map<Long, String> nombresCircuito = nombresCircuito();
        List<FechaPublica> fechas = new ArrayList<>();
        int ronda = 0;
        for (Carrera c : lista) {
            ronda++;
            fechas.add(new FechaPublica(c.getId(), ronda, c.getNombre(), nombresCircuito.get(c.getCircuitoId()),
                c.getFechaHora(), estadoPublico(c.getEstado())));
        }
        return fechas;
    }

    static EstadoFecha estadoPublico(Carrera.Estado estado) {
        return switch (estado) {
            case PROGRAMADA -> EstadoFecha.PROGRAMADA;
            case CARGADA -> EstadoFecha.EN_REVISION;
            case PUBLICADA -> EstadoFecha.PUBLICADA;
            case CANCELADA -> EstadoFecha.CANCELADA;
        };
    }

    private Liga ligaActiva(Long ligaId) {
        return ligas.findById(ligaId).filter(Liga::isActiva)
            .orElseThrow(() -> new RecursoNoEncontradoException("Campeonato no encontrado"));
    }

    private Map<Long, String> nombresEquipo(Long ligaId) {
        Map<Long, String> mapa = new HashMap<>();
        for (Equipo e : equipos.findByLigaIdOrderByNombreAsc(ligaId)) {
            mapa.put(e.getId(), e.getNombre());
        }
        return mapa;
    }

    private Map<Long, String> nombresCircuito() {
        Map<Long, String> mapa = new HashMap<>();
        for (Circuito c : circuitos.findAll()) {
            mapa.put(c.getId(), c.getNombre());
        }
        return mapa;
    }
}
