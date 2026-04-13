import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Navbar           from './components/Navbar';
import ProtectedRoute   from './components/ProtectedRoute';

import Home             from './pages/Home';
import Login            from './pages/Login';
import Register         from './pages/Register';
import RecuperarPassword from './pages/RecuperarPassword';
import CrearReserva     from './pages/CrearReserva';
import MisReservas      from './pages/MisReservas';
import Admin            from './pages/Admin';

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Navbar />
        <Routes>
          {/* Rutas públicas */}
          <Route path="/"          element={<Home />} />
          <Route path="/login"     element={<Login />} />
          <Route path="/register"  element={<Register />} />
          <Route path="/recuperar" element={<RecuperarPassword />} />

          {/* Rutas protegidas — cualquier usuario autenticado */}
          <Route path="/reservar" element={
            <ProtectedRoute>
              <CrearReserva />
            </ProtectedRoute>
          } />
          <Route path="/mis-reservas" element={
            <ProtectedRoute>
              <MisReservas />
            </ProtectedRoute>
          } />

          {/* Rutas solo ADMIN / EMPLEADO */}
          <Route path="/admin" element={
            <ProtectedRoute roles={['ADMIN', 'EMPLEADO']}>
              <Admin />
            </ProtectedRoute>
          } />

          {/* 404 */}
          <Route path="*" element={
            <div className="page" style={{ textAlign: 'center', paddingTop: '5rem' }}>
              <div style={{ fontSize: '4rem' }}>404</div>
              <h2>Página no encontrada</h2>
              <a href="/" className="btn btn-primary" style={{ marginTop: '1rem', display: 'inline-flex' }}>
                Volver al inicio
              </a>
            </div>
          } />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
