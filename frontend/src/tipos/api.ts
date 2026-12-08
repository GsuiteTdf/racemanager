/** Contratos de la API de RaceManager (espejo de los DTO del backend). */

export type EstadoFecha = 'PROGRAMADA' | 'EN_REVISION' | 'PUBLICADA' | 'CANCELADA'

export interface FechaPublica {
  id: number
  ronda: number
  nombre: string
  circuito: string | null
  fechaHora: string
  estado: EstadoFecha
}

export interface CampeonatoResumen {
  id: number
  nombre: string
  temporada: string | null
  descripcion: string | null
  totalFechas: number
  fechasPublicadas: number
  proximaFecha: FechaPublica | null
}

export interface PosicionCampeonato {
  posicion: number
  pilotoId: number
  piloto: string
  nombre: string
  equipo: string | null
  puntos: number
  diferencia: number
  carreras: number
  victorias: number
  podios: number
}

export interface PilotoPublico {
  id: number
  nickname: string
  nombre: string
  equipo: string | null
  campeonatoId: number
  campeonato: string
  posicion: number | null
  puntos: number
}

export interface ResultadoReciente {
  carreraId: number
  carrera: string
  circuito: string | null
  fechaHora: string
  sesion: string
  posicion: number | null
  puntos: number | null
  mejorVueltaMs: number | null
}

export interface PilotoDetalle {
  id: number
  nickname: string
  nombre: string
  equipo: string | null
  campeonatoId: number
  campeonato: string
  posicion: number | null
  puntos: number
  carrerasDisputadas: number
  victorias: number
  podios: number
  mejorVueltaMs: number | null
  resultadosRecientes: ResultadoReciente[]
}

export interface FilaResultado {
  posicion: number | null
  pilotoId: number
  piloto: string | null
  equipo: string | null
  vueltas: number | null
  tiempoTotalMs: number | null
  mejorVueltaMs: number | null
  puntos: number | null
}

export interface SesionResultados {
  tipo: 'PRACTICA' | 'CLASIFICACION' | 'CARRERA'
  nombre: string
  resultados: FilaResultado[]
}

export interface CarreraResultados {
  id: number
  campeonatoId: number
  campeonato: string
  nombre: string
  circuito: string | null
  fechaHora: string
  publicadaEn: string | null
  sesiones: SesionResultados[]
}

export type Disponibilidad = 'ONLINE' | 'OFFLINE' | 'NO_DISPONIBLE'

export interface EstadoServidor {
  id: string
  nombre: string
  disponibilidad: Disponibilidad
  circuito: string | null
  sesionActual: string | null
  pilotosConectados: number | null
  eventoEnCurso: boolean | null
  tipoEvento: 'PRACTICA' | 'CAMPEONATO' | 'FIN_DE_SEMANA' | 'OTRO' | null
  liveTimingUrl: string | null
  actualizadoEn: string | null
  fuente: string
}

// ----------------------------------------------------------------- administración

export interface Liga {
  id: number
  nombre: string
  descripcion: string | null
  temporada: string | null
  activa: boolean
}

export interface Equipo {
  id: number
  nombre: string
}

export interface PilotoGestion {
  id: number
  nombre: string
  nickname: string
  equipoId: number
  equipo: string | null
}

export interface Circuito {
  id: number
  nombre: string
  pais: string | null
  longitudMetros: number | null
  cantidadCurvas: number | null
}

export type EstadoCarrera = 'PROGRAMADA' | 'CARGADA' | 'PUBLICADA' | 'CANCELADA'

export interface CarreraResumen {
  id: number
  nombre: string
  circuitoId: number
  circuito: string | null
  fechaHora: string
  estado: EstadoCarrera
}

export interface Participante {
  pilotoId: number
  nombre: string
  nickname: string
  equipo: string | null
}

export interface ImportacionResumen {
  id: number
  nombreArchivo: string
  estado: EstadoImportacion
  procesadoEn: string | null
}

export interface CarreraDetalle {
  id: number
  ligaId: number
  nombre: string
  circuitoId: number
  circuito: string | null
  fechaHora: string
  estado: EstadoCarrera
  notas: string | null
  publicadaEn: string | null
  participantes: Participante[]
  importaciones: ImportacionResumen[]
}

export type EstadoImportacion = 'PENDIENTE' | 'PROCESADA' | 'CONFIRMADA' | 'RECHAZADA' | 'ERROR'

export interface VueltaParseada {
  numero: number
  tiempoMs: number
  sectoresMs: number[]
  cortes: number
}

export interface ParticipanteParseado {
  ordenEnArchivo: number
  carId: number
  nombre: string
  equipo: string
  modeloVehiculo: string
  mejorVueltaMs: number | null
  tiempoTotalMs: number | null
  vueltas: VueltaParseada[]
}

export interface ResultadoParseado {
  fuente: string
  circuito: string
  configuracionCircuito: string
  tipoSesion: string
  vueltasProgramadas: number
  vueltasRegistradas: number
  eventosRegistrados: number
  participantes: ParticipanteParseado[]
  advertencias: string[]
}

export interface ImportacionVista {
  id: number
  carreraId: number
  nombreArchivo: string
  sha256: string
  tamanoBytes: number
  estado: EstadoImportacion
  resultado: ResultadoParseado
}

export interface Asignacion {
  carId: number
  pilotoId: number
  posicion?: number
  puntos?: number
}
