import { Link, useParams } from 'react-router-dom'
import { publico } from '../../services/publico'
import { formatearFecha, formatearPuntos, formatearTiempo } from '../../utils/formato'
import { useDatos } from '../../utils/useDatos'
import { Cargando, MensajeError } from '../../componentes/Estado'
import { Posicion } from '../../componentes/TablaPosiciones'

export function PilotoPage() {
  const id = Number(useParams().id)
  const { datos: p, cargando, error, noEncontrado, recargar } = useDatos(() => publico.piloto(id), [id])

  if (cargando && !p) return <Cargando />
  if (error) return <MensajeError mensaje={error} reintentar={noEncontrado ? undefined : recargar} />
  if (!p) return null

  const indicadores = [
    { etiqueta: 'Posición', valor: p.posicion ? `${p.posicion}°` : '—' },
    { etiqueta: 'Puntos', valor: formatearPuntos(p.puntos) },
    { etiqueta: 'Carreras', valor: String(p.carrerasDisputadas) },
    { etiqueta: 'Victorias', valor: String(p.victorias) },
    { etiqueta: 'Podios', valor: String(p.podios) },
    { etiqueta: 'Mejor vuelta', valor: formatearTiempo(p.mejorVueltaMs) },
  ]

  return (
    <div className="d-grid gap-3">
      <div>
        <Link to={`/campeonatos/${p.campeonatoId}`} className="rm-link small">{p.campeonato}</Link>
        <h1 className="mb-0 mt-1">{p.nickname}</h1>
        <p className="rm-muted mb-0">{p.nombre} · {p.equipo ?? 'Sin equipo'}</p>
      </div>
      <div className="row g-3">
        {indicadores.map((i) => (
          <div key={i.etiqueta} className="col-6 col-md-4 col-lg-2">
            <div className="rm-card text-center h-100">
              <div className="rm-kpi">{i.valor}</div>
              <small className="rm-muted text-uppercase">{i.etiqueta}</small>
            </div>
          </div>
        ))}
      </div>
      <section className="rm-card">
        <h2 className="rm-card-title">Resultados recientes</h2>
        {p.resultadosRecientes.length === 0 ? <p className="rm-muted mb-0">Sin resultados publicados.</p> : (
          <div className="rm-table-scroll">
            <table className="rm-table">
              <thead>
                <tr><th>Fecha</th><th className="d-none d-sm-table-cell">Circuito</th><th>Pos</th>
                  <th className="num">Mejor vuelta</th><th className="num">Pts</th></tr>
              </thead>
              <tbody>
                {p.resultadosRecientes.map((r) => (
                  <tr key={`${r.carreraId}-${r.sesion}`}>
                    <td>
                      <Link className="rm-link" to={`/carreras/${r.carreraId}`}>{r.carrera}</Link>
                      <div className="rm-muted small">{formatearFecha(r.fechaHora)} · {r.sesion}</div>
                    </td>
                    <td className="d-none d-sm-table-cell rm-muted">{r.circuito ?? '—'}</td>
                    <td><Posicion valor={r.posicion} /></td>
                    <td className="num">{formatearTiempo(r.mejorVueltaMs)}</td>
                    <td className="num fw-bold">{formatearPuntos(r.puntos)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
      <p className="rm-muted small mb-0">Estadísticas calculadas solo con fechas publicadas.</p>
    </div>
  )
}
