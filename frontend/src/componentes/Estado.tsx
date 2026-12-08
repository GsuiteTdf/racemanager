import { etiquetaEstado } from '../utils/formato'

const TONO: Record<string, string> = {
  PUBLICADA: 'rm-badge-ok', CONFIRMADA: 'rm-badge-ok', ONLINE: 'rm-badge-ok',
  EN_REVISION: 'rm-badge-warn', CARGADA: 'rm-badge-warn', PROCESADA: 'rm-badge-warn', NO_DISPONIBLE: 'rm-badge-warn',
  CANCELADA: 'rm-badge-off', RECHAZADA: 'rm-badge-off', ERROR: 'rm-badge-off', OFFLINE: 'rm-badge-off',
}

export function Estado({ valor }: { valor: string }) {
  return <span className={`rm-badge ${TONO[valor] ?? ''}`}>{etiquetaEstado(valor)}</span>
}

export function Cargando({ texto = 'Cargando…' }: { texto?: string }) {
  return <p className="rm-muted" role="status">{texto}</p>
}

export function MensajeError({ mensaje, reintentar }: { mensaje: string; reintentar?: () => void }) {
  return (
    <div className="alert alert-danger d-flex justify-content-between align-items-center gap-2" role="alert">
      <span>{mensaje}</span>
      {reintentar && (
        <button type="button" className="btn btn-sm btn-outline-light" onClick={reintentar}>Reintentar</button>
      )}
    </div>
  )
}

/** Marca visible para datos ficticios de demostración. */
export function EtiquetaDemo({ nombre }: { nombre?: string | null }) {
  return nombre && /demo/i.test(nombre) ? <span className="rm-demo-tag ms-2">Demo</span> : null
}
