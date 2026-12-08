import { Link } from 'react-router-dom'
import type { PosicionCampeonato } from '../tipos/api'
import { formatearDiferencia, formatearPuntos } from '../utils/formato'

export function Posicion({ valor }: { valor: number | null | undefined }) {
  if (valor == null) return <span className="rm-pos">—</span>
  return <span className={`rm-pos ${valor <= 3 ? `rm-pos-${valor}` : ''}`}>{valor}</span>
}

export function TablaPosiciones({ filas, limite }: { filas: PosicionCampeonato[]; limite?: number }) {
  const visibles = limite ? filas.slice(0, limite) : filas
  if (visibles.length === 0) return <p className="rm-muted mb-0">Todavía no hay pilotos registrados.</p>
  return (
    <div className="rm-table-scroll">
      <table className="rm-table">
        <thead>
          <tr>
            <th>Pos</th>
            <th>Piloto</th>
            <th className="d-none d-sm-table-cell">Equipo</th>
            <th className="num">Pts</th>
            <th className="num">Dif.</th>
            <th className="num d-none d-md-table-cell">Vic.</th>
            <th className="num d-none d-md-table-cell">Podios</th>
          </tr>
        </thead>
        <tbody>
          {visibles.map((f) => (
            <tr key={f.pilotoId}>
              <td><Posicion valor={f.posicion} /></td>
              <td><Link className="rm-link" to={`/pilotos/${f.pilotoId}`}>{f.piloto}</Link></td>
              <td className="d-none d-sm-table-cell rm-muted">{f.equipo ?? '—'}</td>
              <td className="num fw-bold">{formatearPuntos(f.puntos)}</td>
              <td className="num rm-muted">{formatearDiferencia(f.diferencia, f.posicion)}</td>
              <td className="num d-none d-md-table-cell">{f.victorias}</td>
              <td className="num d-none d-md-table-cell">{f.podios}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
