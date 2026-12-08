import { useParams } from 'react-router-dom'
import { publico } from '../../services/publico'
import { useDatos } from '../../utils/useDatos'
import { Cargando, EtiquetaDemo, MensajeError } from '../../componentes/Estado'
import { TablaPosiciones } from '../../componentes/TablaPosiciones'
import { Calendario } from '../../componentes/Calendario'

export function CampeonatoPage() {
  const id = Number(useParams().id)
  const { datos, cargando, error, noEncontrado, recargar } = useDatos(
    () => Promise.all([publico.campeonato(id), publico.posiciones(id), publico.fechas(id)]), [id])

  if (cargando && !datos) return <Cargando />
  if (error) return <MensajeError mensaje={error} reintentar={noEncontrado ? undefined : recargar} />
  if (!datos) return null
  const [campeonato, posiciones, fechas] = datos

  return (
    <div className="d-grid gap-3">
      <div>
        <h1 className="mb-1">{campeonato.nombre}<EtiquetaDemo nombre={campeonato.nombre} /></h1>
        <p className="rm-muted mb-0">
          {campeonato.temporada ?? ''} · {campeonato.fechasPublicadas} de {campeonato.totalFechas} fechas disputadas
        </p>
        {campeonato.descripcion && <p className="mt-2 mb-0">{campeonato.descripcion}</p>}
      </div>
      <div className="row g-3">
        <div className="col-lg-8">
          <section className="rm-card h-100">
            <h2 className="rm-card-title">Tabla de posiciones</h2>
            <TablaPosiciones filas={posiciones} />
            <p className="rm-muted small mt-3 mb-0">
              Puntos oficiales asignados por la organización. Solo cuentan las fechas publicadas.
            </p>
          </section>
        </div>
        <div className="col-lg-4">
          <section className="rm-card h-100">
            <h2 className="rm-card-title">Calendario</h2>
            <Calendario fechas={fechas} />
          </section>
        </div>
      </div>
    </div>
  )
}
