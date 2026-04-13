import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { login } from '../services/api';
import { useAuth } from '../context/AuthContext';

export default function Login() {
  const [form, setForm]       = useState({ email: '', contrasena: '' });
  const [error, setError]     = useState('');
  const [loading, setLoading] = useState(false);
  const [verPass, setVerPass] = useState(false);

  const { guardarSesion } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) =>
    setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const datos = await login(form);
      guardarSesion(datos);
      navigate('/');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h2>Inicia sesión</h2>
        <p className="subtitle">Inicia sesión para continuar</p>

        {error && <div className="alert alert-error">⚠️ {error}</div>}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Correo electrónico</label>
            <input
              type="email"
              name="email"
              placeholder="hola@cesur.es"
              value={form.email}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label>Contraseña</label>
            <div style={{ position: 'relative' }}>
              <input
                type={verPass ? 'text' : 'password'}
                name="contrasena"
                placeholder="••••••"
                value={form.contrasena}
                onChange={handleChange}
                required
                style={{ paddingRight: '44px' }}
              />
              <button
                type="button"
                onClick={() => setVerPass(!verPass)}
                style={{
                  position: 'absolute', right: '12px', top: '50%',
                  transform: 'translateY(-50%)', background: 'none',
                  border: 'none', cursor: 'pointer', fontSize: '1.1rem',
                }}
              >
                {verPass ? '🙈' : '👁️'}
              </button>
            </div>
          </div>

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
            {loading ? 'Entrando...' : 'Entrar'}
          </button>
        </form>

        <div className="auth-footer">
          <Link to="/recuperar" style={{ color: 'var(--gris-medio)', display: 'block', marginBottom: '0.5rem' }}>
            ¿Has olvidado la contraseña?
          </Link>
          ¿No estás registrado? <Link to="/register">Regístrate</Link>
        </div>
      </div>
    </div>
  );
}
