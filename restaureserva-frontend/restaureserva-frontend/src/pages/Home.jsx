import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Home() {
  const { usuario, esAdmin, esEmpleado } = useAuth();

  return (
    <>
      {/* Hero */}
      <div className="hero">
        <h1>Bienvenido a RestauReserva</h1>
        <p>Reserva tu mesa de forma rápida y sencilla.<br />Disfruta de la mejor experiencia gastronómica.</p>
        <div className="hero-cta">
          <Link to="/reservar" className="btn btn-white btn-lg">
            🗓️ Reservar Mesa
          </Link>
          {usuario ? (
            <Link to="/mis-reservas" className="btn btn-white-outline btn-lg">
              Ver Mis Reservas
            </Link>
          ) : (
            <Link to="/register" className="btn btn-white-outline btn-lg">
              Crear Cuenta
            </Link>
          )}
          {(esAdmin?.() || esEmpleado?.()) && (
            <Link to="/admin" className="btn btn-white-outline btn-lg">
              ⚙️ Panel Admin
            </Link>
          )}
        </div>
      </div>

      {/* Features */}
      <div className="container">
        <div className="features-grid" style={{ paddingBottom: '3rem' }}>
          <div className="feature-card">
            <div className="feature-icon">🗓️</div>
            <h3>Reserva Fácil</h3>
            <p>Sistema de reservas intuitivo y rápido. Elige fecha, hora y número de personas en segundos.</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">👤</div>
            <h3>Gestiona tu Cuenta</h3>
            <p>Administra todas tus reservas desde un solo lugar. Consulta, modifica o cancela cuando quieras.</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">🔒</div>
            <h3>Seguro y Confiable</h3>
            <p>Tus datos están protegidos en todo momento con acceso por roles y cifrado de contraseñas.</p>
          </div>
        </div>
      </div>
    </>
  );
}
