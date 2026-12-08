import { type FormEvent, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { admin } from '../../services/admin'
import { borrarSesion, obtenerSesion } from '../../services/sesion'
import { aFechaHoraBackend, formatearFecha, mensajeError } from '../../utils/formato'
import { useDatos } from '../../utils/useDatos'
import { Cargando, EtiquetaDemo, Estado, MensajeError } from '../../componentes/Estado'

/** Panel del organizador: campeonatos, carreras, equipos, pilotos y circuitos. */
export function AdminPage() {
  const navegar = useNavigate()
  const params = useParams()
  const sesion = obtenerSesion()
  const ligas = useDatos(admin.ligas, [])
  const ligaId = params.ligaId ? Number(params.ligaId) : ligas.datos?.[0]?.id

  function salir() {
    borrarSesion()
    navegar('/login')
  }

  return (
    <div className="d-grid gap-3">
      <div className="d-flex flex-wrap justify-content-between align-items-end gap-2">
        <div>
          <h1 className="mb-0">Administración</h1>
          <small className="rm-muted">{sesion?.usuario.email} · {sesion?.usuario.roles.join(', ')}</small>
        </div>
        <button type="button" className="btn btn-sm btn-outline-light" onClick={salir}>Cerrar sesión</button>
      </div>

      {ligas.cargando && !ligas.datos && <Cargando />}
      {ligas.error && <MensajeError mensaje={ligas.error} reintentar={ligas.recargar} />}

      <div className="row g-3">
        <div className="col-lg-3">
          <section className="rm-card">
            <h2 className="rm-card-title">Campeonatos</h2>
            <ul className="list-unstyled d-grid gap-1">
              {(ligas.datos ?? []).map((l) => (
                <li key={l.id}>
                  <Link to={`/admin/ligas/${l.id}`} className={`rm-link ${l.id === ligaId ? 'fw-bold' : ''}`}>
                    {l.nombre}
                  </Link>
                  <EtiquetaDemo nombre={l.nombre} />
                </li>
              ))}
              {ligas.datos?.length === 0 && <li className="rm-muted">Creá el primer campeonato.</li>}
            </ul>
            <NuevaLiga alCrear={(id) => { ligas.recargar(); navegar(`/admin/ligas/${id}`) }} />
          </section>
        </div>
        <div className="col-lg-9">
          {ligaId ? <PanelLiga key={ligaId} ligaId={ligaId} /> : null}
        </div>
      </div>
    </div>
  )
}

function NuevaLiga({ alCrear }: { alCrear: (id: number) => void }) {
  const [nombre, setNombre] = useState('')
  const [temporada, setTemporada] = useState('')
  const [error, setError] = useState<string | null>(null)

  async function enviar(e: FormEvent) {
    e.preventDefault()
    setError(null)
    try {
      const liga = await admin.crearLiga({ nombre, temporada: temporada || undefined })
      setNombre(''); setTemporada('')
      alCrear(liga.id)
    } catch (err) { setError(mensajeError(err)) }
  }

  return (
    <form onSubmit={enviar} className="d-grid gap-2 mt-3">
      <input className="form-control form-control-sm" placeholder="Nuevo campeonato" value={nombre}
        onChange={(e) => setNombre(e.target.value)} required maxLength={150} />
      <input className="form-control form-control-sm" placeholder="Temporada (opcional)" value={temporada}
        onChange={(e) => setTemporada(e.target.value)} maxLength={40} />
      {error && <small className="text-danger">{error}</small>}
      <button type="submit" className="btn btn-sm btn-danger">Crear campeonato</button>
    </form>
  )
}

function PanelLiga({ ligaId }: { ligaId: number }) {
  const carreras = useDatos(() => admin.carreras(ligaId), [ligaId])
  const equipos = useDatos(() => admin.equipos(ligaId), [ligaId])
  const pilotos = useDatos(() => admin.pilotos(ligaId), [ligaId])
  const circuitos = useDatos(admin.circuitos, [])

  return (
    <div className="d-grid gap-3">
      <section className="rm-card">
        <div className="d-flex justify-content-between align-items-center">
          <h2 className="rm-card-title mb-0">Carreras</h2>
          <Link to={`/campeonatos/${ligaId}`} className="rm-link small">Ver página pública</Link>
        </div>
        {carreras.error && <MensajeError mensaje={carreras.error} />}
        <div className="rm-table-scroll mt-2">
          <table className="rm-table">
            <thead><tr><th>Fecha</th><th className="d-none d-sm-table-cell">Circuito</th><th>Estado</th><th /></tr></thead>
            <tbody>
              {(carreras.datos ?? []).map((c) => (
                <tr key={c.id}>
                  <td>{c.nombre}<div className="rm-muted small">{formatearFecha(c.fechaHora)}</div></td>
                  <td className="d-none d-sm-table-cell">{c.circuito ?? '—'}</td>
                  <td><Estado valor={c.estado} /></td>
                  <td className="text-end">
                    <Link className="btn btn-sm btn-outline-light" to={`/admin/ligas/${ligaId}/carreras/${c.id}`}>Gestionar</Link>
                  </td>
                </tr>
              ))}
              {carreras.datos?.length === 0 && <tr><td colSpan={4} className="rm-muted">Sin carreras.</td></tr>}
            </tbody>
          </table>
        </div>
        <NuevaCarrera ligaId={ligaId} circuitos={circuitos.datos ?? []} alCrear={carreras.recargar} />
      </section>

      <div className="row g-3">
        <div className="col-md-6">
          <section className="rm-card h-100">
            <h2 className="rm-card-title">Pilotos</h2>
            <ul className="list-unstyled small d-grid gap-1 mb-2" style={{ maxHeight: 240, overflowY: 'auto' }}>
              {(pilotos.datos ?? []).map((p) => (
                <li key={p.id}><strong>{p.nickname}</strong> <span className="rm-muted">· {p.nombre} · {p.equipo}</span></li>
              ))}
              {pilotos.datos?.length === 0 && <li className="rm-muted">Sin pilotos.</li>}
            </ul>
            <NuevoPiloto ligaId={ligaId} equipos={equipos.datos ?? []} alCrear={pilotos.recargar} />
          </section>
        </div>
        <div className="col-md-6 d-grid gap-3">
          <section className="rm-card">
            <h2 className="rm-card-title">Equipos</h2>
            <p className="small mb-2">{(equipos.datos ?? []).map((e) => e.nombre).join(' · ') || <span className="rm-muted">Sin equipos.</span>}</p>
            <FormularioSimple placeholder="Nuevo equipo" boton="Agregar equipo"
              enviar={(nombre) => admin.crearEquipo(ligaId, nombre).then(equipos.recargar)} />
          </section>
          <section className="rm-card">
            <h2 className="rm-card-title">Circuitos</h2>
            <p className="small mb-2">{(circuitos.datos ?? []).map((c) => c.nombre).join(' · ') || <span className="rm-muted">Sin circuitos.</span>}</p>
            <FormularioSimple placeholder="Nuevo circuito" boton="Agregar circuito"
              enviar={(nombre) => admin.crearCircuito({ nombre }).then(circuitos.recargar)} />
          </section>
        </div>
      </div>
    </div>
  )
}

function FormularioSimple({ placeholder, boton, enviar }:
  { placeholder: string; boton: string; enviar: (valor: string) => Promise<unknown> }) {
  const [valor, setValor] = useState('')
  const [error, setError] = useState<string | null>(null)
  async function alEnviar(e: FormEvent) {
    e.preventDefault()
    setError(null)
    try { await enviar(valor.trim()); setValor('') } catch (err) { setError(mensajeError(err)) }
  }
  return (
    <form onSubmit={alEnviar} className="d-flex gap-2 flex-wrap">
      <input className="form-control form-control-sm" style={{ maxWidth: 260 }} placeholder={placeholder}
        value={valor} onChange={(e) => setValor(e.target.value)} required maxLength={150} />
      <button type="submit" className="btn btn-sm btn-outline-light">{boton}</button>
      {error && <small className="text-danger w-100">{error}</small>}
    </form>
  )
}

function NuevoPiloto({ ligaId, equipos, alCrear }:
  { ligaId: number; equipos: { id: number; nombre: string }[]; alCrear: () => void }) {
  const [nombre, setNombre] = useState('')
  const [nickname, setNickname] = useState('')
  const [equipoId, setEquipoId] = useState('')
  const [error, setError] = useState<string | null>(null)

  async function enviar(e: FormEvent) {
    e.preventDefault()
    setError(null)
    try {
      await admin.crearPiloto(ligaId, { nombre, nickname, equipoId: Number(equipoId) })
      setNombre(''); setNickname('')
      alCrear()
    } catch (err) { setError(mensajeError(err)) }
  }

  if (equipos.length === 0) return <p className="rm-muted small mb-0">Creá un equipo antes de registrar pilotos.</p>
  return (
    <form onSubmit={enviar} className="d-grid gap-2">
      <div className="d-flex gap-2">
        <input className="form-control form-control-sm" placeholder="Nombre" value={nombre}
          onChange={(e) => setNombre(e.target.value)} required maxLength={120} />
        <input className="form-control form-control-sm" placeholder="Nickname" value={nickname}
          onChange={(e) => setNickname(e.target.value)} required maxLength={80} />
      </div>
      <select className="form-select form-select-sm" value={equipoId} onChange={(e) => setEquipoId(e.target.value)} required>
        <option value="">Equipo…</option>
        {equipos.map((e) => <option key={e.id} value={e.id}>{e.nombre}</option>)}
      </select>
      {error && <small className="text-danger">{error}</small>}
      <button type="submit" className="btn btn-sm btn-outline-light">Registrar piloto</button>
    </form>
  )
}

function NuevaCarrera({ ligaId, circuitos, alCrear }:
  { ligaId: number; circuitos: { id: number; nombre: string }[]; alCrear: () => void }) {
  const navegar = useNavigate()
  const [nombre, setNombre] = useState('')
  const [circuitoId, setCircuitoId] = useState('')
  const [fechaHora, setFechaHora] = useState('')
  const [error, setError] = useState<string | null>(null)

  async function enviar(e: FormEvent) {
    e.preventDefault()
    setError(null)
    try {
      const carrera = await admin.crearCarrera(ligaId, {
        nombre, circuitoId: Number(circuitoId), fechaHora: aFechaHoraBackend(fechaHora),
      })
      alCrear()
      navegar(`/admin/ligas/${ligaId}/carreras/${carrera.id}`)
    } catch (err) { setError(mensajeError(err)) }
  }

  return (
    <form onSubmit={enviar} className="row g-2 mt-3 align-items-end">
      <div className="col-md-4">
        <label className="form-label small rm-muted mb-1" htmlFor="carrera-nombre">Nueva carrera</label>
        <input id="carrera-nombre" className="form-control form-control-sm" placeholder="Fecha 6 - Monza"
          value={nombre} onChange={(e) => setNombre(e.target.value)} required maxLength={150} />
      </div>
      <div className="col-md-3">
        <select className="form-select form-select-sm" value={circuitoId} aria-label="Circuito"
          onChange={(e) => setCircuitoId(e.target.value)} required>
          <option value="">Circuito…</option>
          {circuitos.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
        </select>
      </div>
      <div className="col-md-3">
        <input type="datetime-local" className="form-control form-control-sm" value={fechaHora} aria-label="Fecha y hora"
          onChange={(e) => setFechaHora(e.target.value)} required />
      </div>
      <div className="col-md-2 d-grid">
        <button type="submit" className="btn btn-sm btn-danger">Crear</button>
      </div>
      {error && <small className="text-danger">{error}</small>}
    </form>
  )
}
