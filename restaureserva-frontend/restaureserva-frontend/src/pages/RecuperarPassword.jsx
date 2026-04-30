import { useState } from 'react';
import { Link } from 'react-router-dom';
import { recuperarPassword } from '../services/api';

/**
 * RecuperarPassword.jsx
 * Pantalla de recuperación de credenciales.
 * Llama al endpoint POST /api/auth/recuperar-password con el email del usuario.
 * Siempre muestra mensaje de éxito (el backend no revela si el email existe).
 */
export default function RecuperarPassword() {
  const [email, setEmail]     = useState('');
  const [enviado, setEnviado] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError]     = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await recuperarPassword(email);
      setEnviado(true);
    } catch (err) {
      // Incluso con error de red mostramos el mensaje genérico por seguridad
      setEnviado(true);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div style={{ textAlign: 'center', marginBottom: '1.5rem' }}>
          <div style={{ fontSize: '2.5rem', marginBottom: '0.5rem' }}>🔑</div>
          <h2>¿Has olvidado tu contraseña?</h2>
          <p className="subtitle" style={{ color: 'var(--gris-medio)', fontSize: '0.9rem' }}>
            Introduce tu correo y te enviaremos instrucciones para recuperar el acceso.
          </p>
        </div>

        {enviado ? (
          <div className="alert alert-success">
            ✅ Si ese correo está registrado, recibirás instrucciones en breve.
            Revisa también tu carpeta de spam.
          </div>
        ) : (
          <form onSubmit={handleSubmit}>
            {error && <div className="alert alert-error">⚠️ {error}</div>}

            <div className="form-group">
              <label>Correo electrónico</label>
              <input
                type="email"
                placeholder="hola@ejemplo.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                autoFocus
              />
            </div>

            <button
              type="submit"
              className="btn btn-primary"
              style={{ width: '100%', justifyContent: 'center', marginTop: '0.5rem' }}
              disabled={loading}
            >
              {loading ? 'Enviando...' : '📧 Recuperar contraseña'}
            </button>
          </form>
        )}

        <div className="auth-footer" style={{ marginTop: '1.5rem', textAlign: 'center' }}>
          <Link to="/login">← Volver al inicio de sesión</Link>
        </div>
      </div>
    </div>
  );
}
