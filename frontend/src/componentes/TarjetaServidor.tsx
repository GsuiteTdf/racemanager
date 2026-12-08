import type { EstadoServidor } from '../tipos/api'
import { Estado } from './Estado'

export function TarjetaServidor({ servidor }: { servidor: EstadoServidor }) {
  const sinDatos = servidor.disponibilidad === 'NO_DISPONIBLE'
  return (
    <div className="rm-card h-100">
      <div className="d-flex justify-content-between align-items-start gap-2 mb-2">
        <h3 className="h5 mb-0">{servidor.nombre}</h3>
        <Estado valor={servidor.disponibilidad} />
      </div>
      {sinDatos ? (
        <p className="rm-muted small mb-2">
          Estado en vivo no disponible: la conexión con el servidor todavía no está habilitada.
        </p>
      ) : (
        <dl className="row small mb-2">
          <dt className="col-6 rm-muted">Circuito</dt><dd className="col-6 mb-1">{servidor.circuito ?? '—'}</dd>
          <dt className="col-6 rm-muted">Sesión</dt><dd className="col-6 mb-1">{servidor.sesionActual ?? '—'}</dd>
          <dt className="col-6 rm-muted">Pilotos</dt><dd className="col-6 mb-1">{servidor.pilotosConectados ?? '—'}</dd>
          <dt className="col-6 rm-muted">Evento</dt>
          <dd className="col-6 mb-1">{servidor.eventoEnCurso ? (servidor.tipoEvento ?? 'En curso') : 'Sin evento'}</dd>
        </dl>
      )}
      {servidor.fuente === 'FIXTURE_DESARROLLO' && <p className="rm-demo-tag mb-2">Datos de prueba</p>}
      {servidor.liveTimingUrl && (
        <a className="btn btn-sm btn-outline-light" href={servidor.liveTimingUrl} target="_blank" rel="noopener noreferrer">
          Live timing ↗
        </a>
      )}
    </div>
  )
}
