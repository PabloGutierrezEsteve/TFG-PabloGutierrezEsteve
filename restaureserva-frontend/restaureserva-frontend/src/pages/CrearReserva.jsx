import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { crearReserva, getHorarios } from '../services/api';

export default function CrearReserva() {
  const navigate  = useNavigate();
  const hoy = new Date().toISOString().split('T')[0];

  const [form, setForm] = useState({
    fecha: '', hora: '', numeroComensales: 2, observaciones: '',
  });
  const [horarios, setHorarios] = useState([]);
  const [error, setError]       = useState('');
  const [exito, setExito]       = useState('');
  const [loading, setLoading]   = useState(false);

  useEffect(() => {
    getHorarios().then(setHorarios).catch(() => {});
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: name === 'numeroComensales' ? parseInt(value) : value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setExito('');
    setLoading(true);
    try {
      await crearReserva(form);
      setExito('✅ ¡Reserva creada correctamente! Redirigiendo...');
      setTimeout(() => navigate('/mis-reservas'), 2000);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page">
      <div className="container" style={{ maxWidth: 520 }}>
        <Link to="/" className="back-link">← Volver al inicio</Link>

        <div className="card">
          <div style={{ textAlign: 'center', marginBottom: '1.5rem' }}>
            <div style={{ fontSize: '2.5rem', marginBottom: '0.5rem' }}>🗓️</div>
            <h2 style={{ fontSize: '1.6rem' }}>Crear Reserva</h2>
            <p style={{ color: 'var(--gris-medio)', fontSize: '0.9rem' }}>
              Completa los datos de tu reserva
            </p>
          </div>

          {error && <div className="alert alert-error">⚠️ {error}</div>}
          {exito && <div className="alert alert-success">{exito}</div>}

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>📅 Fecha</label>
              <input
                type="date"
                name="fecha"
                min={hoy}
                value={form.fecha}
                onChange={handleChange}
                required
              />
            </div>

            <div className="form-group">
              <label>🕐 Hora</label>
              <input
                type="time"
                name="hora"
                value={form.hora}
                onChange={handleChange}
                required
              />
            </div>

            <div className="form-group">
              <label>👥 Número de personas</label>
              <input
                type="number"
                name="numeroComensales"
                min="1"
                max="20"
                value={form.numeroComensales}
                onChange={handleChange}
                required
              />
            </div>

            <div className="form-group">
              <label>📝 Observaciones <span style={{ color: 'var(--gris-medio)', fontWeight: 400 }}>(opcional)</span></label>
              <textarea
                name="observaciones"
                placeholder="Alergias, preferencias de mesa, ocasión especial..."
                value={form.observaciones}
                onChange={handleChange}
              />
            </div>

            <button
              type="submit"
              className="btn btn-primary"
              style={{ width: '100%', justifyContent: 'center' }}
              disabled={loading}
            >
              {loading ? 'Buscando mesa disponible...' : '✔ Confirmar Reserva'}
            </button>
          </form>

          {/* Info horarios */}
          {horarios.length > 0 && (
            <div className="alert alert-info" style={{ marginTop: '1.2rem', display: 'block', fontSize: '0.84rem' }}>
              <strong>Horario de atención:</strong><br />
              {horarios.map((h) => (
                <span key={h.id}>
                  {h.diaSemana}: {h.horaApertura} – {h.horaCierre}
                  {'  '}
                </span>
              ))}
            </div>
          )}

          <p style={{ textAlign: 'center', color: 'var(--gris-medio)', fontSize: '0.82rem', marginTop: '1rem' }}>
            Capacidad máxima por mesa: 20 personas
          </p>
        </div>
      </div>
    </div>
  );
}
