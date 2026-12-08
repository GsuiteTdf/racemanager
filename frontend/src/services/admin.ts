import { api } from './api'
import type {
  Asignacion, CarreraDetalle, CarreraResumen, Circuito, Equipo, ImportacionVista, Liga, PilotoGestion,
} from '../tipos/api'

/** API de administración (requiere sesión de ADMIN o del Manager de la liga). */
export const admin = {
  ligas: () => api.get<Liga[]>('/ligas').then((r) => r.data),
  crearLiga: (datos: { nombre: string; temporada?: string; descripcion?: string }) =>
    api.post<Liga>('/ligas', datos).then((r) => r.data),

  equipos: (ligaId: number) => api.get<Equipo[]>(`/ligas/${ligaId}/equipos`).then((r) => r.data),
  crearEquipo: (ligaId: number, nombre: string) =>
    api.post<Equipo>(`/ligas/${ligaId}/equipos`, { nombre }).then((r) => r.data),

  pilotos: (ligaId: number) => api.get<PilotoGestion[]>(`/ligas/${ligaId}/pilotos`).then((r) => r.data),
  crearPiloto: (ligaId: number, datos: { nombre: string; nickname: string; equipoId: number }) =>
    api.post<PilotoGestion>(`/ligas/${ligaId}/pilotos`, datos).then((r) => r.data),

  circuitos: () => api.get<Circuito[]>('/circuitos').then((r) => r.data),
  crearCircuito: (datos: { nombre: string; pais?: string; longitudMetros?: number; cantidadCurvas?: number }) =>
    api.post<Circuito>('/circuitos', datos).then((r) => r.data),

  carreras: (ligaId: number) => api.get<CarreraResumen[]>(`/ligas/${ligaId}/carreras`).then((r) => r.data),
  carrera: (ligaId: number, carreraId: number) =>
    api.get<CarreraDetalle>(`/ligas/${ligaId}/carreras/${carreraId}`).then((r) => r.data),
  crearCarrera: (ligaId: number, datos: { nombre: string; circuitoId: number; fechaHora: string; notas?: string }) =>
    api.post<CarreraDetalle>(`/ligas/${ligaId}/carreras`, datos).then((r) => r.data),
  definirParticipantes: (ligaId: number, carreraId: number, pilotoIds: number[]) =>
    api.put<CarreraDetalle>(`/ligas/${ligaId}/carreras/${carreraId}/participantes`, { pilotoIds })
      .then((r) => r.data),
  publicar: (ligaId: number, carreraId: number) =>
    api.post<CarreraDetalle>(`/ligas/${ligaId}/carreras/${carreraId}/publicar`).then((r) => r.data),

  cargarResultado: (ligaId: number, carreraId: number, archivo: File) => {
    const datos = new FormData()
    datos.append('archivo', archivo)
    // Evita el JSON por defecto del cliente; axios deja que el navegador agregue el boundary.
    return api.post<ImportacionVista>(`/ligas/${ligaId}/carreras/${carreraId}/importaciones`, datos, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }).then((r) => r.data)
  },
  importacion: (ligaId: number, carreraId: number, importacionId: number) =>
    api.get<ImportacionVista>(`/ligas/${ligaId}/carreras/${carreraId}/importaciones/${importacionId}`)
      .then((r) => r.data),
  confirmar: (ligaId: number, carreraId: number, importacionId: number, asignaciones: Asignacion[]) =>
    api.post<ImportacionVista>(
      `/ligas/${ligaId}/carreras/${carreraId}/importaciones/${importacionId}/confirmar`, { asignaciones },
    ).then((r) => r.data),
  rechazar: (ligaId: number, carreraId: number, importacionId: number) =>
    api.post<ImportacionVista>(`/ligas/${ligaId}/carreras/${carreraId}/importaciones/${importacionId}/rechazar`)
      .then((r) => r.data),
}
