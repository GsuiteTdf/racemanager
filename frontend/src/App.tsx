import { Route, Routes } from 'react-router-dom'
import { Layout } from './componentes/Layout'
import { RequiereSesion } from './componentes/RequiereSesion'
import { LoginPage } from './modules/auth/LoginPage'
import { InicioPage } from './paginas/publico/InicioPage'
import { ServidoresPage } from './paginas/publico/ServidoresPage'
import { CampeonatosPage } from './paginas/publico/CampeonatosPage'
import { CampeonatoPage } from './paginas/publico/CampeonatoPage'
import { CarreraPage } from './paginas/publico/CarreraPage'
import { PilotosPage } from './paginas/publico/PilotosPage'
import { PilotoPage } from './paginas/publico/PilotoPage'
import { AdminPage } from './paginas/admin/AdminPage'
import { AdminCarreraPage } from './paginas/admin/AdminCarreraPage'

function NoEncontrada() {
  return (
    <div className="rm-card">
      <h1 className="h3">Página no encontrada</h1>
      <p className="rm-muted mb-0">La dirección no existe.</p>
    </div>
  )
}

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/" element={<InicioPage />} />
        <Route path="/servidores" element={<ServidoresPage />} />
        <Route path="/campeonatos" element={<CampeonatosPage />} />
        <Route path="/campeonatos/:id" element={<CampeonatoPage />} />
        <Route path="/carreras/:id" element={<CarreraPage />} />
        <Route path="/pilotos" element={<PilotosPage />} />
        <Route path="/pilotos/:id" element={<PilotoPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route element={<RequiereSesion />}>
          <Route path="/admin" element={<AdminPage />} />
          <Route path="/admin/ligas/:ligaId" element={<AdminPage />} />
          <Route path="/admin/ligas/:ligaId/carreras/:carreraId" element={<AdminCarreraPage />} />
        </Route>
        <Route path="*" element={<NoEncontrada />} />
      </Route>
    </Routes>
  )
}
