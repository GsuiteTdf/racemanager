import { useCallback, useEffect, useState } from 'react'
import axios from 'axios'
import { mensajeError } from './formato'

export interface Datos<T> {
  datos: T | null
  cargando: boolean
  error: string | null
  /** La API respondió 404: reintentar no tiene sentido. */
  noEncontrado: boolean
  recargar: () => void
}

/**
 * Carga datos asíncronos con estado de carga y error. `intervaloMs` activa una actualización
 * periódica (por ejemplo, el estado de servidores cada 30 s).
 */
export function useDatos<T>(cargar: () => Promise<T>, dependencias: unknown[], intervaloMs?: number): Datos<T> {
  const [datos, setDatos] = useState<T | null>(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [noEncontrado, setNoEncontrado] = useState(false)
  const [version, setVersion] = useState(0)
  // eslint-disable-next-line react-hooks/exhaustive-deps
  const cargarMemo = useCallback(cargar, dependencias)

  useEffect(() => {
    let vigente = true
    setCargando(true)
    cargarMemo()
      .then((resultado) => { if (vigente) { setDatos(resultado); setError(null); setNoEncontrado(false) } })
      .catch((e) => {
        if (!vigente) return
        setError(mensajeError(e, 'No se pudieron cargar los datos.'))
        setNoEncontrado(axios.isAxiosError(e) && e.response?.status === 404)
      })
      .finally(() => { if (vigente) setCargando(false) })
    return () => { vigente = false }
  }, [cargarMemo, version])

  useEffect(() => {
    if (!intervaloMs) return
    const id = window.setInterval(() => setVersion((v) => v + 1), intervaloMs)
    return () => window.clearInterval(id)
  }, [intervaloMs])

  const recargar = useCallback(() => setVersion((v) => v + 1), [])
  return { datos, cargando, error, noEncontrado, recargar }
}
