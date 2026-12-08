import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { obtenerSesion } from '../services/sesion'

/** Protege las rutas de administración. La autorización real la decide siempre el backend. */
export function RequiereSesion() {
  const ubicacion = useLocation()
  if (!obtenerSesion()) {
    return <Navigate to="/login" replace state={{ desde: ubicacion.pathname }} />
  }
  return <Outlet />
}
