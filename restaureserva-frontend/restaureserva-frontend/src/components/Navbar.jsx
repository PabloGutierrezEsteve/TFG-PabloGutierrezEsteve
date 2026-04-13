import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { usuario, cerrarSesion, esAdmin, esEmpleado } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    cerrarSesion();
    navigate('/');
  };

  return (
    <nav className="navbar">
      <Link to="/" className="navbar-brand">
        🍽️ <span>Restau</span>Reserva
      </Link>

      <div className="navbar-links">
        {usuario ? (
          <>
            {/* Links según el rol */}
            <Link to="/mis-reservas" className="btn btn-ghost">Mis Reservas</Link>
            {(esAdmin() || esEmpleado()) && (
              <Link to="/admin" className="btn btn-ghost">Panel Admin</Link>
            )}

            {/* Info usuario */}
            <span style={{ fontSize: '0.88rem', color: 'var(--gris-medio)' }}>
              Hola, <strong style={{ color: 'var(--negro)' }}>{usuario.nombre}</strong>
            </span>
            <span className={`badge badge-${usuario.rol.toLowerCase()}`}>{usuario.rol}</span>

            <button className="btn btn-outline btn-sm" onClick={handleLogout}>
              Salir
            </button>
          </>
        ) : (
          <>
            <Link to="/login" className="btn btn-ghost">Iniciar sesión</Link>
            <Link to="/register" className="btn btn-primary">Registrarse</Link>
          </>
        )}
      </div>
    </nav>
  );
}
