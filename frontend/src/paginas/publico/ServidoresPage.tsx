import { publico } from '../../services/publico'
import { formatearFecha } from '../../utils/formato'
import { useDatos } from '../../utils/useDatos'
import { Cargando, MensajeError } from '../../componentes/Estado'
import { TarjetaServidor } from '../../componentes/TarjetaServidor'

/** Estado de los servidores; se actualiza cada 30 segundos. */
export function ServidoresPage() {
  const { datos, cargando, error, recargar } = useDatos(publico.servidores, [], 30_000)
  const actualizado = datos?.find((s) => s.actualizadoEn)?.actualizadoEn ?? null

  return (
    <div className="d-grid gap-3">
      <div className="d-flex flex-wrap justify-content-between align-items-end gap-2">
        <div>
          <h1 className="mb-1">Servidores</h1>
          <p className="rm-muted mb-0">Estado de los servidores de Assetto Corsa de la competencia.</p>
        </div>
        <small className="rm-muted">
          {actualizado ? `Actualizado: ${formatearFecha(actualizado)}` : ''} · se actualiza cada 30 s
        </small>
      </div>
      {cargando && !datos && <Cargando />}
      {error && <MensajeError mensaje={error} reintentar={recargar} />}
      {datos && datos.length === 0 && (
        <div className="rm-card"><p className="mb-0 rm-muted">La organización todavía no configuró servidores.</p></div>
      )}
      <div className="row g-3">
        {(datos ?? []).map((s) => (
          <div key={s.id} className="col-md-6 col-lg-4"><TarjetaServidor servidor={s} /></div>
        ))}
      </div>
    </div>
  )
}
