import { useState } from 'react'
import { Link, NavLink, Outlet, useLocation } from 'react-router-dom'
import { obtenerSesion } from '../services/sesion'

export function Layout() {
  const [abierto, setAbierto] = useState(false)
  const ubicacion = useLocation()
  const sesion = obtenerSesion()
  const cerrar = () => setAbierto(false)

  return (
    <>
      <header className="rm-header">
        <div className="container rm-header-inner">
          <Link to="/" className="rm-brand" onClick={cerrar}>
            <span>RACE</span>MANAGER
          </Link>
          <button type="button" className="rm-menu-btn" aria-label="Abrir menú" aria-expanded={abierto}
            onClick={() => setAbierto((a) => !a)}>
            ☰
          </button>
          <nav className={`rm-nav ${abierto ? 'abierto' : ''}`} key={ubicacion.pathname} aria-label="Principal">
            <NavLink to="/" end onClick={cerrar}>Inicio</NavLink>
            <NavLink to="/campeonatos" onClick={cerrar}>Campeonato</NavLink>
            <NavLink to="/pilotos" onClick={cerrar}>Pilotos</NavLink>
            <NavLink to="/servidores" onClick={cerrar}>Servidores</NavLink>
            <NavLink to={sesion ? '/admin' : '/login'} onClick={cerrar}>{sesion ? 'Admin' : 'Ingresar'}</NavLink>
          </nav>
        </div>
      </header>
      <main className="rm-main">
        <div className="container">
          <Outlet />
        </div>
      </main>
      <footer className="rm-footer">
        <div className="container d-flex flex-wrap justify-content-between gap-2">
          <span>RaceManager · Trabajo Final TUPaD — UTN</span>
          <span>Resultados oficiales publicados por la organización.</span>
        </div>
      </footer>
    </>
  )
}
