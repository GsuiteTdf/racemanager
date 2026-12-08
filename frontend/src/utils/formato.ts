/** Formateo de datos de carrera para la interfaz. Sin dependencias: fácil de probar. */

/** 98907 ms → "1:38.907"; 3723456 ms → "1:02:03.456". */
export function formatearTiempo(ms: number | null | undefined): string {
  if (ms == null || !Number.isFinite(ms) || ms <= 0) return '—'
  const total = Math.round(ms)
  const milis = total % 1000
  const segundos = Math.floor(total / 1000) % 60
  const minutos = Math.floor(total / 60000) % 60
  const horas = Math.floor(total / 3600000)
  const mmm = String(milis).padStart(3, '0')
  const ss = String(segundos).padStart(2, '0')
  if (horas > 0) return `${horas}:${String(minutos).padStart(2, '0')}:${ss}.${mmm}`
  return `${minutos}:${ss}.${mmm}`
}

/** Puntos sin ceros decimales innecesarios: 25 → "25", 12.5 → "12,5". */
export function formatearPuntos(puntos: number | null | undefined): string {
  if (puntos == null || !Number.isFinite(puntos)) return '—'
  return new Intl.NumberFormat('es-AR', { maximumFractionDigits: 2 }).format(puntos)
}

/** Diferencia con el líder: 0 → "Líder"; 7 → "-7". */
export function formatearDiferencia(diferencia: number | null | undefined, posicion: number): string {
  if (posicion === 1 || diferencia == null || diferencia === 0) return posicion === 1 ? 'Líder' : '—'
  return `-${formatearPuntos(diferencia)}`
}

/** Fecha y hora local corta: "dom 15 nov 2026, 21:00". */
export function formatearFecha(iso: string | null | undefined): string {
  if (!iso) return '—'
  const fecha = new Date(iso)
  if (Number.isNaN(fecha.getTime())) return '—'
  return new Intl.DateTimeFormat('es-AR', {
    weekday: 'short', day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit',
  }).format(fecha)
}

const ETIQUETAS_ESTADO: Record<string, string> = {
  PROGRAMADA: 'Programada',
  EN_REVISION: 'En revisión',
  CARGADA: 'Cargada (sin publicar)',
  PUBLICADA: 'Publicada',
  CANCELADA: 'Cancelada',
  PROCESADA: 'Pendiente de revisión',
  CONFIRMADA: 'Confirmada',
  RECHAZADA: 'Rechazada',
  ERROR: 'Error',
  ONLINE: 'Online',
  OFFLINE: 'Offline',
  NO_DISPONIBLE: 'Sin datos',
}

export function etiquetaEstado(estado: string): string {
  return ETIQUETAS_ESTADO[estado] ?? estado
}

/** Convierte un valor datetime-local ("2026-12-20T21:00") al formato del backend. */
export function aFechaHoraBackend(valor: string): string {
  return valor.length === 16 ? `${valor}:00` : valor
}

/** Mensaje de error legible a partir de una respuesta de la API. */
export function mensajeError(error: unknown, porDefecto = 'No se pudo completar la operación.'): string {
  const respuesta = (error as { response?: { status?: number; data?: { error?: string } } })?.response
  if (respuesta?.data?.error) return respuesta.data.error
  if (respuesta?.status === 401) return 'La sesión venció. Volvé a iniciar sesión.'
  if (respuesta?.status === 403) return 'No tenés permisos para esta operación.'
  if (respuesta?.status === 404) return 'No se encontró el recurso solicitado.'
  return porDefecto
}
