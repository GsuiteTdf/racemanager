import { type ChangeEvent, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { admin } from '../../services/admin'
import type { CarreraDetalle, ImportacionVista, PilotoGestion } from '../../tipos/api'
import { type FilaRevision, circuitoCoincide, puntosANumero, sugerirPiloto, validarRevision } from '../../utils/asociacion'
import { formatearFecha, formatearTiempo, mensajeError } from '../../utils/formato'
import { useDatos } from '../../utils/useDatos'
import { Cargando, Estado, MensajeError } from '../../componentes/Estado'

/**
 * Gestión de una carrera: participantes → carga del JSON de Assetto Corsa → revisión
 * (asociación CarId ↔ piloto, posición y puntos oficiales) → confirmar o rechazar → publicar.
 */
export function AdminCarreraPage() {
  const ligaId = Number(useParams().ligaId)
  const carreraId = Number(useParams().carreraId)
  const carrera = useDatos(() => admin.carrera(ligaId, carreraId), [ligaId, carreraId])
  const pilotos = useDatos(() => admin.pilotos(ligaId), [ligaId])
  const [aviso, setAviso] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  if (carrera.cargando && !carrera.datos) return <Cargando />
  if (carrera.error) return <MensajeError mensaje={carrera.error} reintentar={carrera.recargar} />
  const c = carrera.datos
  if (!c) return null

  async function publicar() {
    setError(null); setAviso(null)
    if (!window.confirm('¿Publicar los resultados? Quedarán visibles para todos.')) return
    try {
      await admin.publicar(ligaId, carreraId)
      setAviso('Carrera publicada. Los resultados ya son públicos.')
      carrera.recargar()
    } catch (err) { setError(mensajeError(err)) }
  }

  return (
    <div className="d-grid gap-3">
      <div>
        <Link to={`/admin/ligas/${ligaId}`} className="rm-link small">← Volver al campeonato</Link>
        <div className="d-flex flex-wrap align-items-center gap-2 mt-2">
          <h1 className="mb-0">{c.nombre}</h1>
          <Estado valor={c.estado} />
        </div>
        <p className="rm-muted mb-0">{c.circuito ?? ''} · {formatearFecha(c.fechaHora)}</p>
      </div>

      <Pasos carrera={c} />
      {aviso && <div className="alert alert-success mb-0">{aviso}</div>}
      {error && <MensajeError mensaje={error} />}

      <Participantes carrera={c} pilotos={pilotos.datos ?? []} alGuardar={carrera.recargar} />

      {c.estado === 'PROGRAMADA' && (
        <Importacion carrera={c} alCambiar={carrera.recargar} />
      )}

      {c.estado === 'CARGADA' && (
        <section className="rm-card">
          <h2 className="rm-card-title">Publicación</h2>
          <p>Los resultados están confirmados pero todavía no son públicos.</p>
          <button type="button" className="btn btn-danger" onClick={publicar}>Publicar carrera</button>
        </section>
      )}

      {c.estado === 'PUBLICADA' && (
        <section className="rm-card">
          <h2 className="rm-card-title">Publicada</h2>
          <p className="mb-2">Publicada el {formatearFecha(c.publicadaEn)}.</p>
          <Link className="btn btn-outline-light btn-sm" to={`/carreras/${c.id}`}>Ver resultados públicos</Link>
        </section>
      )}

      <section className="rm-card">
        <h2 className="rm-card-title">Historial de importaciones</h2>
        {c.importaciones.length === 0 ? <p className="rm-muted mb-0">Sin archivos cargados.</p> : (
          <ul className="list-unstyled mb-0 d-grid gap-1">
            {c.importaciones.map((i) => (
              <li key={i.id} className="d-flex gap-2 align-items-center">
                <Estado valor={i.estado} /> <span>{i.nombreArchivo}</span>
                <small className="rm-muted">{formatearFecha(i.procesadoEn)}</small>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}

function Pasos({ carrera }: { carrera: CarreraDetalle }) {
  const pasos = ['Participantes', 'Cargar JSON', 'Revisar y confirmar', 'Publicar']
  const enRevision = carrera.importaciones.some((i) => i.estado === 'PROCESADA')
  const actual = carrera.estado === 'PROGRAMADA'
    ? (enRevision ? 2 : carrera.participantes.length > 0 ? 1 : 0)
    : carrera.estado === 'CARGADA' ? 3 : 4
  return (
    <ol className="d-flex flex-wrap gap-2 list-unstyled mb-0">
      {pasos.map((p, i) => (
        <li key={p} className={`rm-badge ${i < actual ? 'rm-badge-ok' : ''}`}>{i + 1}. {p}</li>
      ))}
    </ol>
  )
}

function Participantes({ carrera, pilotos, alGuardar }:
  { carrera: CarreraDetalle; pilotos: PilotoGestion[]; alGuardar: () => void }) {
  const editable = carrera.estado === 'PROGRAMADA'
  const [seleccion, setSeleccion] = useState<Set<number>>(new Set(carrera.participantes.map((p) => p.pilotoId)))
  const [error, setError] = useState<string | null>(null)
  const [guardado, setGuardado] = useState(false)

  useEffect(() => {
    setSeleccion(new Set(carrera.participantes.map((p) => p.pilotoId)))
  }, [carrera.participantes])

  function alternar(id: number) {
    setGuardado(false)
    setSeleccion((s) => {
      const nuevo = new Set(s)
      if (nuevo.has(id)) nuevo.delete(id); else nuevo.add(id)
      return nuevo
    })
  }

  async function guardar() {
    setError(null)
    try {
      await admin.definirParticipantes(carrera.ligaId, carrera.id, [...seleccion])
      setGuardado(true)
      alGuardar()
    } catch (err) { setError(mensajeError(err)) }
  }

  return (
    <section className="rm-card">
      <h2 className="rm-card-title">Participantes ({carrera.participantes.length})</h2>
      {!editable ? (
        <p className="mb-0">{carrera.participantes.map((p) => p.nickname).join(' · ') || 'Sin participantes.'}</p>
      ) : (
        <>
          {pilotos.length === 0 && <p className="rm-muted">Registrá pilotos en el panel del campeonato.</p>}
          <div className="row g-1 mb-2">
            {pilotos.map((p) => (
              <div key={p.id} className="col-sm-6 col-md-4">
                <label className="form-check d-flex gap-2 align-items-center">
                  <input type="checkbox" className="form-check-input" checked={seleccion.has(p.id)}
                    onChange={() => alternar(p.id)} />
                  <span>{p.nickname} <small className="rm-muted">({p.equipo})</small></span>
                </label>
              </div>
            ))}
          </div>
          <div className="d-flex gap-2 align-items-center">
            <button type="button" className="btn btn-sm btn-outline-light" onClick={guardar}>Guardar participantes</button>
            {guardado && <small className="text-success">Guardado</small>}
            {error && <small className="text-danger">{error}</small>}
          </div>
        </>
      )}
    </section>
  )
}

function Importacion({ carrera, alCambiar }: { carrera: CarreraDetalle; alCambiar: () => void }) {
  const pendiente = carrera.importaciones.find((i) => i.estado === 'PROCESADA')
  const [vista, setVista] = useState<ImportacionVista | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [subiendo, setSubiendo] = useState(false)

  useEffect(() => {
    if (pendiente && !vista) {
      admin.importacion(carrera.ligaId, carrera.id, pendiente.id)
        .then((v) => { if (v.estado === 'PROCESADA') setVista(v) })
        .catch((err) => setError(mensajeError(err)))
    }
  }, [pendiente, vista, carrera.ligaId, carrera.id])

  async function cargar(e: ChangeEvent<HTMLInputElement>) {
    const archivo = e.target.files?.[0]
    e.target.value = ''
    if (!archivo) return
    setError(null); setSubiendo(true)
    try {
      const resultado = await admin.cargarResultado(carrera.ligaId, carrera.id, archivo)
      setVista(resultado)
      alCambiar()
    } catch (err) {
      setError(mensajeError(err, 'No se pudo procesar el archivo.'))
    } finally { setSubiendo(false) }
  }

  return (
    <section className="rm-card">
      <h2 className="rm-card-title">Resultado de Assetto Corsa</h2>
      {!vista && (
        <>
          <p className="small rm-muted">
            Archivo JSON del servidor dedicado (máx. 2 MB). Se valida y se muestra una vista previa:
            nada se publica hasta que lo confirmes y publiques.
          </p>
          <input type="file" accept=".json,application/json" className="form-control" onChange={cargar}
            disabled={subiendo || carrera.participantes.length === 0} aria-label="Archivo JSON de resultados" />
          {carrera.participantes.length === 0 && (
            <small className="text-warning d-block mt-1">Primero guardá los participantes de la carrera.</small>
          )}
          {subiendo && <Cargando texto="Procesando archivo…" />}
        </>
      )}
      {error && <div className="mt-2"><MensajeError mensaje={error} /></div>}
      {vista && (
        <Revision carrera={carrera} vista={vista}
          alTerminar={() => { setVista(null); alCambiar() }} />
      )}
    </section>
  )
}

function Revision({ carrera, vista, alTerminar }:
  { carrera: CarreraDetalle; vista: ImportacionVista; alTerminar: () => void }) {
  const r = vista.resultado
  const [filas, setFilas] = useState<FilaRevision[]>(() => r.participantes.map((p) => ({
    carId: p.carId,
    pilotoId: sugerirPiloto(p.nombre, carrera.participantes),
    posicion: p.ordenEnArchivo,
    puntos: '',
  })))
  const [error, setError] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  function actualizar(carId: number, cambio: Partial<FilaRevision>) {
    setFilas((actuales) => actuales.map((f) => (f.carId === carId ? { ...f, ...cambio } : f)))
  }

  async function confirmar() {
    const problema = validarRevision(filas)
    if (problema) { setError(problema); return }
    setError(null); setEnviando(true)
    try {
      await admin.confirmar(carrera.ligaId, carrera.id, vista.id, filas.map((f) => ({
        carId: f.carId, pilotoId: f.pilotoId as number, posicion: f.posicion, puntos: puntosANumero(f.puntos),
      })))
      alTerminar()
    } catch (err) { setError(mensajeError(err)) } finally { setEnviando(false) }
  }

  async function rechazar() {
    if (!window.confirm('¿Rechazar esta importación? No se generarán resultados.')) return
    setEnviando(true)
    try { await admin.rechazar(carrera.ligaId, carrera.id, vista.id); alTerminar() }
    catch (err) { setError(mensajeError(err)) } finally { setEnviando(false) }
  }

  return (
    <div className="d-grid gap-3">
      <div className="d-flex flex-wrap gap-3 small">
        <span><span className="rm-muted">Archivo:</span> {vista.nombreArchivo}</span>
        <span><span className="rm-muted">Circuito:</span> {r.circuito} {r.configuracionCircuito}</span>
        <span><span className="rm-muted">Sesión:</span> {r.tipoSesion}</span>
        <span><span className="rm-muted">Vueltas registradas:</span> {r.vueltasRegistradas}</span>
      </div>
      {!circuitoCoincide(r.circuito, carrera.circuito) && (
        <div className="alert alert-warning small mb-0" role="alert">
          El archivo es del circuito «{r.circuito}» y la fecha está programada en «{carrera.circuito}».
          Verificá que sea el resultado correcto antes de confirmar.
        </div>
      )}
      {r.advertencias.length > 0 && (
        <ul className="small text-warning mb-0">
          {r.advertencias.map((a) => <li key={a}>{a}</li>)}
        </ul>
      )}
      <p className="small mb-0">
        Asociá cada participante del archivo con un piloto inscripto. Las sugerencias por nombre son solo una
        ayuda: verificalas. Definí la posición oficial y los puntos que otorga el reglamento de la liga.
      </p>
      <div className="rm-table-scroll">
        <table className="rm-table">
          <thead>
            <tr><th>Archivo</th><th className="num d-none d-md-table-cell">Mejor vuelta</th>
              <th className="num d-none d-md-table-cell">Total</th><th>Piloto</th><th>Pos.</th><th>Puntos</th></tr>
          </thead>
          <tbody>
            {r.participantes.map((p) => {
              const fila = filas.find((f) => f.carId === p.carId)!
              const sugerido = sugerirPiloto(p.nombre, carrera.participantes)
              return (
                <tr key={p.carId}>
                  <td>
                    <strong>{p.nombre}</strong>
                    <div className="rm-muted small">CarId {p.carId} · {p.modeloVehiculo} · {p.vueltas.length} vueltas</div>
                  </td>
                  <td className="num d-none d-md-table-cell">{formatearTiempo(p.mejorVueltaMs)}</td>
                  <td className="num d-none d-md-table-cell">{formatearTiempo(p.tiempoTotalMs)}</td>
                  <td style={{ minWidth: 170 }}>
                    <select className="form-select form-select-sm" value={fila.pilotoId ?? ''}
                      aria-label={`Piloto para ${p.nombre}`}
                      onChange={(e) => actualizar(p.carId, { pilotoId: e.target.value ? Number(e.target.value) : null })}>
                      <option value="">Elegir…</option>
                      {carrera.participantes.map((c) => <option key={c.pilotoId} value={c.pilotoId}>{c.nickname}</option>)}
                    </select>
                    {sugerido != null && fila.pilotoId === sugerido && (
                      <small className="text-warning">Sugerido por nombre</small>
                    )}
                  </td>
                  <td style={{ width: 80 }}>
                    <input type="number" min={1} className="form-control form-control-sm" value={fila.posicion}
                      aria-label={`Posición de ${p.nombre}`}
                      onChange={(e) => actualizar(p.carId, { posicion: Number(e.target.value) })} />
                  </td>
                  <td style={{ width: 100 }}>
                    <input inputMode="decimal" className="form-control form-control-sm" value={fila.puntos}
                      placeholder="0" aria-label={`Puntos de ${p.nombre}`}
                      onChange={(e) => actualizar(p.carId, { puntos: e.target.value })} />
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>
      {error && <MensajeError mensaje={error} />}
      <div className="d-flex gap-2">
        <button type="button" className="btn btn-danger" onClick={confirmar} disabled={enviando}>Confirmar resultados</button>
        <button type="button" className="btn btn-outline-light" onClick={rechazar} disabled={enviando}>Rechazar</button>
      </div>
    </div>
  )
}
