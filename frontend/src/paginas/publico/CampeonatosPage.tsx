import { Link } from 'react-router-dom'
import { publico } from '../../services/publico'
import { useDatos } from '../../utils/useDatos'
import { Cargando, EtiquetaDemo, MensajeError } from '../../componentes/Estado'

export function CampeonatosPage() {
  const { datos, cargando, error, recargar } = useDatos(publico.campeonatos, [])
  return (
    <div className="d-grid gap-3">
      <h1 className="mb-0">Campeonatos</h1>
      {cargando && !datos && <Cargando />}
      {error && <MensajeError mensaje={error} reintentar={recargar} />}
      {datos && datos.length === 0 && <p className="rm-muted">Todavía no hay campeonatos.</p>}
      <div className="row g-3">
        {(datos ?? []).map((c) => (
          <div key={c.id} className="col-md-6">
            <Link to={`/campeonatos/${c.id}`} className="rm-list-link">
              <div className="rm-card h-100">
                <div className="h4 rm-display mb-1">{c.nombre}<EtiquetaDemo nombre={c.nombre} /></div>
                <div className="rm-muted">{c.temporada ?? ''}</div>
                <div className="mt-2">{c.fechasPublicadas} / {c.totalFechas} fechas disputadas</div>
              </div>
            </Link>
          </div>
        ))}
      </div>
    </div>
  )
}
