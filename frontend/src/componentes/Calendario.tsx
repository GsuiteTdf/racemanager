import { Link } from 'react-router-dom'
import type { FechaPublica } from '../tipos/api'
import { formatearFecha } from '../utils/formato'
import { Estado } from './Estado'

export function Calendario({ fechas }: { fechas: FechaPublica[] }) {
  if (fechas.length === 0) return <p className="rm-muted mb-0">Sin fechas en el calendario.</p>
  return (
    <ol className="list-unstyled mb-0 d-grid gap-2">
      {fechas.map((f) => (
        <li key={f.id} className="d-flex justify-content-between align-items-center gap-2 border-bottom border-secondary-subtle pb-2">
          <div>
            <div className="rm-display fw-bold">
              R{f.ronda} · {f.estado === 'PUBLICADA'
                ? <Link className="rm-link" to={`/carreras/${f.id}`}>{f.nombre}</Link>
                : f.nombre}
            </div>
            <small className="rm-muted">{f.circuito ?? 'Circuito a definir'} · {formatearFecha(f.fechaHora)}</small>
          </div>
          <Estado valor={f.estado} />
        </li>
      ))}
    </ol>
  )
}
