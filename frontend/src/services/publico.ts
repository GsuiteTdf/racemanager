import { api } from './api'
import type {
  CampeonatoResumen, CarreraResultados, EstadoServidor, FechaPublica, PilotoDetalle, PilotoPublico,
  PosicionCampeonato,
} from '../tipos/api'

/** API pública de solo lectura (sin autenticación). */
export const publico = {
  campeonatos: () => api.get<CampeonatoResumen[]>('/public/campeonatos').then((r) => r.data),
  campeonato: (id: number) => api.get<CampeonatoResumen>(`/public/campeonatos/${id}`).then((r) => r.data),
  fechas: (id: number) => api.get<FechaPublica[]>(`/public/campeonatos/${id}/fechas`).then((r) => r.data),
  posiciones: (id: number) =>
    api.get<PosicionCampeonato[]>(`/public/campeonatos/${id}/posiciones`).then((r) => r.data),
  pilotos: (campeonatoId?: number) =>
    api.get<PilotoPublico[]>('/public/pilotos', { params: campeonatoId ? { campeonatoId } : {} })
      .then((r) => r.data),
  piloto: (id: number) => api.get<PilotoDetalle>(`/public/pilotos/${id}`).then((r) => r.data),
  resultados: (carreraId: number) =>
    api.get<CarreraResultados>(`/public/carreras/${carreraId}/resultados`).then((r) => r.data),
  servidores: () => api.get<EstadoServidor[]>('/public/servidores').then((r) => r.data),
}
