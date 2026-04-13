import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { getMisReservas, cancelarReserva } from '../services/api';

export default function MisReservas() {
  const [reservas, setReservas] = useState([]);
  const [loading, setLoading]   = useState(true);
  const [error, setError]       = useState('');
  const [confirmarId, setConfirmarId] = useState(null); // modal confirmación

  const cargar = async () => {
    try {
      const datos = await getMisReservas();
      setReservas(datos);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { cargar(); }, []);

  const handleCancelar = async (id) => {
    try {
      await cancelarReserva(id);
      setConfirmarId(null);
      cargar();
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const formatFecha = (fecha) =>
    new Date(fecha + 'T00:00:00').toLocaleDateString('es-ES', {
      weekday: 'long', day: 'numeric', month: 'long', year: 'numeric',
    });

  if (loading) return <div className="spinner" />;

  return (
    <div className="page">
      <div className="container">
        <Link to="/" className="back-link">← Volver al inicio</Link>

        <div className="page-header">
          <div>
            <h1>Mis Reservas</h1>
            <p>Gestiona todas tus reservas activas</p>
          </div>
          <Link to="/reservar" className="btn btn-primary">+ Nueva Reserva</Link>
        </div>

        {error && <div className="alert alert-error">⚠️ {error}</div>}

        {reservas.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">🗓️</div>
            <p>No tienes reservas todavía.</p>
            <Link to="/reservar" className="btn btn-primary" style={{ marginTop: '1rem' }}>
              Hacer mi primera reserva
            </Link>
          </div>
        ) : (
          reservas.map((r) => (
            <div
              key={r.id}
              className={`reserva-card ${r.estado.toLowerCase()}`}
            >
              <div className="reserva-header">
                <div>
                  <div className="reserva-id">Reserva #{r.id}</div>
                  <div className="reserva-nombre">A nombre de {r.usuario?.nombre} {r.usuario?.apellidos}</div>
                </div>
                <span className={`badge badge-${r.estado.toLowerCase()}`}>{r.estado}</span>
              </div>

              <div className="reserva-details">
                <div className="reserva-detail">
                  📅 <strong>{formatFecha(r.fecha)}</strong>
                </div>
                <div className="reserva-detail">
                  🕐 <strong>{r.hora?.slice(0, 5)}</strong>
                </div>
                <div className="reserva-detail">
                  👥 <strong>{r.numeroComensales} personas</strong>
                </div>
                {r.mesa && (
                  <div className="reserva-detail">
                    🪑 Mesa <strong>#{r.mesa.numero}</strong>
                    <span style={{ color: 'var(--gris-medio)', fontSize: '0.82rem' }}>
                      ({r.mesa.ubicacion})
                    </span>
                  </div>
                )}
              </div>

              {r.observaciones && (
                <p style={{ marginTop: '0.75rem', fontSize: '0.87rem', color: 'var(--gris-oscuro)' }}>
                  📝 {r.observaciones}
                </p>
              )}

              {r.estado !== 'CANCELADA' && (
                <div className="reserva-actions">
                  <button
                    className="btn btn-danger btn-sm"
                    onClick={() => setConfirmarId(r.id)}
                  >
                    🗑️ Cancelar
                  </button>
                </div>
              )}
            </div>
          ))
        )}
      </div>

      {/* Modal confirmación cancelar */}
      {confirmarId && (
        <div className="modal-overlay" onClick={() => setConfirmarId(null)}>
          <div className="modal-box" onClick={(e) => e.stopPropagation()}>
            <h3>¿Cancelar reserva?</h3>
            <p>Esta acción no se puede deshacer. ¿Estás seguro de que quieres cancelar la reserva #{confirmarId}?</p>
            <div className="modal-actions">
              <button className="btn btn-ghost" onClick={() => setConfirmarId(null)}>No, volver</button>
              <button className="btn btn-danger" onClick={() => handleCancelar(confirmarId)}>Sí, cancelar</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
