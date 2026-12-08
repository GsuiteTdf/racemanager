import { Link } from 'react-router-dom'
import { publico } from '../../services/publico'
import type { CampeonatoResumen, FechaPublica, PosicionCampeonato } from '../../tipos/api'
import { formatearFecha, formatearPuntos } from '../../utils/formato'
import { useDatos } from '../../utils/useDatos'
import { Cargando, EtiquetaDemo, MensajeError } from '../../componentes/Estado'
import { TablaPosiciones } from '../../componentes/TablaPosiciones'
import { TarjetaServidor } from '../../componentes/TarjetaServidor'

interface Tablero {
  campeonato: CampeonatoResumen | null
  fechas: FechaPublica[]
  posiciones: PosicionCampeonato[]
}

/** Campeonato a destacar: el que tenga más fechas publicadas (o el primero). */
async function cargarTablero(): Promise<Tablero> {
  const campeonatos = await publico.campeonatos()
  if (campeonatos.length === 0) return { campeonato: null, fechas: [], posiciones: [] }
  const activo = [...campeonatos].sort((a, b) => b.fechasPublicadas - a.fechasPublicadas)[0]
  const [fechas, posiciones] = await Promise.all([publico.fechas(activo.id), publico.posiciones(activo.id)])
  return { campeonato: activo, fechas, posiciones }
}

export function InicioPage() {
  const tablero = useDatos(cargarTablero, [])
  const servidores = useDatos(publico.servidores, [], 30_000)

  const datos = tablero.datos
  const ultimas = (datos?.fechas ?? []).filter((f) => f.estado === 'PUBLICADA').slice(-3).reverse()

  return (
    <div className="d-grid gap-4">
      <section className="rm-hero">
        <p className="text-uppercase rm-muted fw-semibold mb-2">Simracing · Assetto Corsa</p>
        <h1><span>Race</span>Manager</h1>
        <p className="lead mt-3 mb-0 col-lg-7">
          Resultados oficiales, posiciones del campeonato y estado de los servidores, en un solo lugar.
        </p>
      </section>

      {tablero.cargando && !datos && <Cargando />}
      {tablero.error && <MensajeError mensaje={tablero.error} reintentar={tablero.recargar} />}

      {datos && !datos.campeonato && (
        <div className="rm-card"><p className="mb-0 rm-muted">Todavía no hay campeonatos publicados.</p></div>
      )}

      {datos?.campeonato && (
        <>
          <section className="row g-3">
            <div className="col-md-4">
              <div className="rm-card h-100">
                <h2 className="rm-card-title">Campeonato activo</h2>
                <Link to={`/campeonatos/${datos.campeonato.id}`} className="rm-link h4 rm-display">
                  {datos.campeonato.nombre}
                </Link>
                <EtiquetaDemo nombre={datos.campeonato.nombre} />
                <p className="rm-muted mb-0 mt-2">{datos.campeonato.temporada ?? ''}</p>
                <p className="mb-0 mt-3">
                  <span className="rm-kpi">{datos.campeonato.fechasPublicadas}</span>
                  <span className="rm-muted"> / {datos.campeonato.totalFechas} fechas disputadas</span>
                </p>
              </div>
            </div>
            <div className="col-md-4">
              <div className="rm-card h-100">
                <h2 className="rm-card-title">Próxima fecha</h2>
                {datos.campeonato.proximaFecha ? (
                  <>
                    <div className="h4 rm-display mb-1">{datos.campeonato.proximaFecha.nombre}</div>
                    <div>{datos.campeonato.proximaFecha.circuito ?? 'Circuito a definir'}</div>
                    <div className="rm-muted">{formatearFecha(datos.campeonato.proximaFecha.fechaHora)}</div>
                  </>
                ) : <p className="rm-muted mb-0">No hay fechas programadas.</p>}
              </div>
            </div>
            <div className="col-md-4">
              <div className="rm-card h-100">
                <h2 className="rm-card-title">Líderes</h2>
                <ol className="list-unstyled mb-0 d-grid gap-2">
                  {datos.posiciones.slice(0, 3).map((p) => (
                    <li key={p.pilotoId} className="d-flex justify-content-between">
                      <Link className="rm-link" to={`/pilotos/${p.pilotoId}`}>{p.posicion}. {p.piloto}</Link>
                      <span className="fw-bold">{formatearPuntos(p.puntos)} pts</span>
                    </li>
                  ))}
                  {datos.posiciones.length === 0 && <li className="rm-muted">Sin pilotos registrados.</li>}
                </ol>
              </div>
            </div>
          </section>

          <section className="row g-3">
            <div className="col-lg-7">
              <div className="rm-card h-100">
                <h2 className="rm-card-title">Tabla general</h2>
                <TablaPosiciones filas={datos.posiciones} limite={8} />
                <Link to={`/campeonatos/${datos.campeonato.id}`} className="btn btn-sm btn-outline-light mt-3">
                  Ver campeonato completo
                </Link>
              </div>
            </div>
            <div className="col-lg-5">
              <div className="rm-card h-100">
                <h2 className="rm-card-title">Últimos resultados</h2>
                {ultimas.length === 0 ? <p className="rm-muted mb-0">Todavía no hay resultados publicados.</p> : (
                  <ul className="list-unstyled mb-0 d-grid gap-2">
                    {ultimas.map((f) => (
                      <li key={f.id}>
                        <Link className="rm-link rm-display" to={`/carreras/${f.id}`}>{f.nombre}</Link>
                        <div className="rm-muted small">{f.circuito} · {formatearFecha(f.fechaHora)}</div>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            </div>
          </section>
        </>
      )}

      <section>
        <div className="d-flex justify-content-between align-items-center mb-2">
          <h2 className="h4 mb-0">Servidores</h2>
          <Link to="/servidores" className="rm-link small">Ver todos</Link>
        </div>
        {servidores.error && <MensajeError mensaje={servidores.error} />}
        {servidores.datos && servidores.datos.length === 0 && (
          <p className="rm-muted">No hay servidores configurados.</p>
        )}
        <div className="row g-3">
          {(servidores.datos ?? []).slice(0, 3).map((s) => (
            <div key={s.id} className="col-md-4"><TarjetaServidor servidor={s} /></div>
          ))}
        </div>
      </section>
    </div>
  )
}
