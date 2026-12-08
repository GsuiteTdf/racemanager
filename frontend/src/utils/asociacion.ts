import type { Participante } from '../tipos/api'

/** Normaliza para comparar nombres: minúsculas, sin acentos ni espacios extremos. */
export function normalizar(texto: string): string {
  return texto.normalize('NFD').replace(/[̀-ͯ]/g, '').trim().toLowerCase()
}

/**
 * Sugiere el piloto inscripto cuyo nickname o nombre coincide EXACTAMENTE con el nombre del
 * archivo. Es solo una sugerencia visible: el organizador debe revisarla antes de confirmar.
 * Si hay más de una coincidencia no sugiere nada (ambigüedad).
 */
export function sugerirPiloto(nombreEnArchivo: string, inscriptos: Participante[]): number | null {
  const buscado = normalizar(nombreEnArchivo)
  if (!buscado) return null
  const coincidencias = inscriptos.filter(
    (p) => normalizar(p.nickname) === buscado || normalizar(p.nombre) === buscado)
  return coincidencias.length === 1 ? coincidencias[0].pilotoId : null
}

export interface FilaRevision {
  carId: number
  pilotoId: number | null
  posicion: number
  puntos: string
}

/** Valida la revisión antes de enviarla; devuelve el primer problema encontrado o null. */
export function validarRevision(filas: FilaRevision[]): string | null {
  if (filas.some((f) => f.pilotoId == null)) return 'Asigná un piloto a cada participante del archivo.'
  const pilotos = new Set(filas.map((f) => f.pilotoId))
  if (pilotos.size !== filas.length) return 'Un mismo piloto está asignado a más de un participante.'
  if (filas.some((f) => !Number.isInteger(f.posicion) || f.posicion < 1)) return 'Las posiciones deben ser enteros positivos.'
  const posiciones = new Set(filas.map((f) => f.posicion))
  if (posiciones.size !== filas.length) return 'Hay posiciones repetidas.'
  for (const f of filas) {
    if (f.puntos.trim() === '') continue
    const valor = Number(f.puntos.replace(',', '.'))
    if (!Number.isFinite(valor) || valor < 0 || valor > 9999.99) return 'Los puntos deben ser números entre 0 y 9999,99.'
  }
  return null
}

/** Convierte los puntos ingresados ("12,5") al número que espera la API; vacío = sin puntos. */
export function puntosANumero(texto: string): number | undefined {
  if (texto.trim() === '') return undefined
  return Math.round(Number(texto.replace(',', '.')) * 100) / 100
}

/** Palabras significativas de un nombre de circuito ("ks_nurburgring" → ["nurburgring"]). */
function palabrasCircuito(texto: string): string[] {
  return normalizar(texto).replace(/^ks_/, '').split(/[^a-z0-9]+/).filter((p) => p.length >= 3)
}

/**
 * Indica si el circuito del archivo parece corresponder al de la fecha. Es una heurística solo
 * para advertir al organizador (no bloquea): coincide si comparten alguna palabra significativa.
 * Sin datos suficientes devuelve true para no generar falsas alarmas.
 */
export function circuitoCoincide(circuitoArchivo: string | null | undefined,
  circuitoFecha: string | null | undefined): boolean {
  const archivo = palabrasCircuito(circuitoArchivo ?? '')
  const fecha = palabrasCircuito(circuitoFecha ?? '')
  if (archivo.length === 0 || fecha.length === 0) return true
  return archivo.some((a) => fecha.some((f) => f.includes(a) || a.includes(f)))
}
