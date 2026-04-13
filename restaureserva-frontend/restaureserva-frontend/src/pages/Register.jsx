import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { register } from '../services/api';
import { useAuth } from '../context/AuthContext';

export default function Register() {
  const [form, setForm] = useState({
    nombre: '', apellidos: '', email: '',
    contrasena: '', telefono: '',
  });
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

    if (form.contrasena.length < 6) {
      setError('La contraseña debe tener al menos 6 caracteres');
      return;
    }

    setLoading(true);
    try {
      const datos = await register(form);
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
        <h2>Regístrate</h2>
        <p className="subtitle">Crea tu cuenta para reservar</p>

        {error && <div className="alert alert-error">⚠️ {error}</div>}

        <form onSubmit={handleSubmit}>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0 1rem' }}>
            <div className="form-group">
              <label>Nombre</label>
              <input type="text" name="nombre" placeholder="Pablo"
                value={form.nombre} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label>Apellidos</label>
              <input type="text" name="apellidos" placeholder="Gutiérrez"
                value={form.apellidos} onChange={handleChange} required />
            </div>
          </div>

          <div className="form-group">
            <label>Correo electrónico</label>
            <input type="email" name="email" placeholder="hola@cesur.es"
              value={form.email} onChange={handleChange} required />
          </div>

          <div className="form-group">
            <label>Contraseña</label>
            <div style={{ position: 'relative' }}>
              <input
                type={verPass ? 'text' : 'password'}
                name="contrasena" placeholder="Mínimo 6 caracteres"
                value={form.contrasena} onChange={handleChange}
                required style={{ paddingRight: '44px' }}
              />
              <button type="button" onClick={() => setVerPass(!verPass)}
                style={{ position: 'absolute', right: '12px', top: '50%',
                  transform: 'translateY(-50%)', background: 'none',
                  border: 'none', cursor: 'pointer', fontSize: '1.1rem' }}>
                {verPass ? '🙈' : '👁️'}
              </button>
            </div>
          </div>

          <div className="form-group">
            <label>Teléfono <span style={{ color: 'var(--gris-medio)', fontWeight: 400 }}>(opcional)</span></label>
            <input type="tel" name="telefono" placeholder="600 000 000"
              value={form.telefono} onChange={handleChange} />
          </div>

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
            {loading ? 'Registrando...' : 'Crear cuenta'}
          </button>
        </form>

        <div className="auth-footer">
          ¿Ya tienes cuenta? <Link to="/login">Inicia sesión</Link>
        </div>
      </div>
    </div>
  );
}
