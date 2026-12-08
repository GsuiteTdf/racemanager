import { useState } from 'react'
import { Link } from 'react-router-dom'
import { publico } from '../../services/publico'
import { formatearPuntos } from '../../utils/formato'
import { useDatos } from '../../utils/useDatos'
import { Cargando, MensajeError } from '../../componentes/Estado'
import { Posicion } from '../../componentes/TablaPosiciones'

export function PilotosPage() {
  const { datos, cargando, error, recargar } = useDatos(() => publico.pilotos(), [])
  const [filtro, setFiltro] = useState('')
  const texto = filtro.trim().toLowerCase()
  const visibles = (datos ?? [])
    .filter((p) => !texto || `${p.nickname} ${p.nombre} ${p.equipo ?? ''}`.toLowerCase().includes(texto))
    .sort((a, b) => (a.posicion ?? 999) - (b.posicion ?? 999))

  return (
    <div className="d-grid gap-3">
      <div className="d-flex flex-wrap justify-content-between align-items-end gap-2">
        <h1 className="mb-0">Pilotos</h1>
        <input className="form-control" style={{ maxWidth: 280 }} placeholder="Buscar piloto o equipo"
          value={filtro} onChange={(e) => setFiltro(e.target.value)} aria-label="Buscar piloto" />
      </div>
      {cargando && !datos && <Cargando />}
      {error && <MensajeError mensaje={error} reintentar={recargar} />}
      {datos && visibles.length === 0 && <p className="rm-muted">No hay pilotos para mostrar.</p>}
      <div className="row g-3">
        {visibles.map((p) => (
          <div key={p.id} className="col-sm-6 col-lg-4">
            <Link to={`/pilotos/${p.id}`} className="rm-list-link">
              <div className="rm-card d-flex align-items-center gap-3">
                <Posicion valor={p.posicion} />
                <div className="flex-grow-1">
                  <div className="rm-display h5 mb-0">{p.nickname}</div>
                  <small className="rm-muted">{p.equipo ?? 'Sin equipo'} · {p.campeonato}</small>
                </div>
                <div className="text-end"><div className="fw-bold">{formatearPuntos(p.puntos)}</div><small className="rm-muted">pts</small></div>
              </div>
            </Link>
          </div>
        ))}
      </div>
    </div>
  )
}
