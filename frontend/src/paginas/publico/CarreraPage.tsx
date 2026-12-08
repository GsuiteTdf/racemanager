import { Link, useParams } from 'react-router-dom'
import { publico } from '../../services/publico'
import { formatearFecha, formatearPuntos, formatearTiempo } from '../../utils/formato'
import { useDatos } from '../../utils/useDatos'
import { Cargando, MensajeError } from '../../componentes/Estado'
import { Posicion } from '../../componentes/TablaPosiciones'

export function CarreraPage() {
  const id = Number(useParams().id)
  const { datos, cargando, error, noEncontrado, recargar } = useDatos(() => publico.resultados(id), [id])

  if (cargando && !datos) return <Cargando />
  if (error) return <MensajeError mensaje={error} reintentar={noEncontrado ? undefined : recargar} />
  if (!datos) return null

  return (
    <div className="d-grid gap-3">
      <div>
        <Link to={`/campeonatos/${datos.campeonatoId}`} className="rm-link small">{datos.campeonato}</Link>
        <h1 className="mb-1 mt-1">{datos.nombre}</h1>
        <p className="rm-muted mb-0">{datos.circuito ?? ''} · {formatearFecha(datos.fechaHora)}</p>
      </div>
      {datos.sesiones.map((sesion) => {
        const mejor = Math.min(...sesion.resultados.map((r) => r.mejorVueltaMs ?? Infinity))
        return (
          <section key={sesion.nombre} className="rm-card">
            <h2 className="rm-card-title">{sesion.nombre}</h2>
            <div className="rm-table-scroll">
              <table className="rm-table">
                <thead>
                  <tr>
                    <th>Pos</th><th>Piloto</th><th className="d-none d-sm-table-cell">Equipo</th>
                    <th className="num">Vueltas</th><th className="num d-none d-md-table-cell">Tiempo total</th>
                    <th className="num">Mejor vuelta</th><th className="num">Pts</th>
                  </tr>
                </thead>
                <tbody>
                  {sesion.resultados.map((r) => (
                    <tr key={r.pilotoId}>
                      <td><Posicion valor={r.posicion} /></td>
                      <td><Link className="rm-link" to={`/pilotos/${r.pilotoId}`}>{r.piloto ?? '—'}</Link></td>
                      <td className="d-none d-sm-table-cell rm-muted">{r.equipo ?? '—'}</td>
                      <td className="num">{r.vueltas ?? '—'}</td>
                      <td className="num d-none d-md-table-cell">{formatearTiempo(r.tiempoTotalMs)}</td>
                      <td className={`num ${r.mejorVueltaMs === mejor ? 'fw-bold text-danger' : ''}`}>
                        {formatearTiempo(r.mejorVueltaMs)}
                      </td>
                      <td className="num fw-bold">{formatearPuntos(r.puntos)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        )
      })}
    </div>
  )
}
