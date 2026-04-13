import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  getUsuarios, eliminarUsuario,
  getMesas, crearMesa, eliminarMesa,
  getAllReservas, cambiarEstadoReserva,
} from '../services/api';

export default function Admin() {
  const [tab, setTab] = useState('reservas'); // 'reservas' | 'mesas' | 'usuarios'

  const [reservas, setReservas]   = useState([]);
  const [mesas, setMesas]         = useState([]);
  const [usuarios, setUsuarios]   = useState([]);
  const [loading, setLoading]     = useState(true);
  const [error, setError]         = useState('');

  // Formulario nueva mesa
  const [formMesa, setFormMesa] = useState({ numero: '', capacidad: '', ubicacion: 'INTERIOR' });
  const [exitoMesa, setExitoMesa] = useState('');

  const cargarTodo = async () => {
    setLoading(true);
    try {
      const [r, m, u] = await Promise.all([getAllReservas(), getMesas(), getUsuarios()]);
      setReservas(r);
      setMesas(m);
      setUsuarios(u);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { cargarTodo(); }, []);

  const handleEstado = async (id, estado) => {
    try {
      await cambiarEstadoReserva(id, estado);
      cargarTodo();
    } catch (err) { alert(err.message); }
  };

  const handleEliminarUsuario = async (id) => {
    if (!window.confirm('¿Desactivar este usuario?')) return;
    try { await eliminarUsuario(id); cargarTodo(); } catch (err) { alert(err.message); }
  };

  const handleEliminarMesa = async (id) => {
    if (!window.confirm('¿Desactivar esta mesa?')) return;
    try { await eliminarMesa(id); cargarTodo(); } catch (err) { alert(err.message); }
  };

  const handleCrearMesa = async (e) => {
    e.preventDefault();
    setExitoMesa('');
    try {
      await crearMesa({ ...formMesa, numero: parseInt(formMesa.numero), capacidad: parseInt(formMesa.capacidad) });
      setExitoMesa('✅ Mesa creada');
      setFormMesa({ numero: '', capacidad: '', ubicacion: 'INTERIOR' });
      cargarTodo();
    } catch (err) { alert(err.message); }
  };

  const formatFecha = (f) =>
    new Date(f + 'T00:00:00').toLocaleDateString('es-ES', { day: '2-digit', month: '2-digit', year: 'numeric' });

  if (loading) return <div className="spinner" />;

  return (
    <div className="page">
      <div className="container">
        <Link to="/" className="back-link">← Volver al inicio</Link>

        <div className="page-header">
          <div>
            <h1>⚙️ Panel de Administrador</h1>
            <p>Gestiona usuarios, mesas y reservas del restaurante</p>
          </div>
        </div>

        {/* Stats rápidas */}
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(160px,1fr))', gap: '1rem', marginBottom: '2rem' }}>
          {[
            { label: 'Reservas activas', value: reservas.filter(r => r.estado !== 'CANCELADA').length, emoji: '🗓️' },
            { label: 'Mesas activas',    value: mesas.length,    emoji: '🪑' },
            { label: 'Usuarios',         value: usuarios.length, emoji: '👤' },
          ].map(s => (
            <div key={s.label} className="card" style={{ textAlign: 'center', padding: '1.2rem' }}>
              <div style={{ fontSize: '1.8rem' }}>{s.emoji}</div>
              <div style={{ fontFamily: 'Montserrat', fontWeight: 800, fontSize: '1.8rem', color: 'var(--naranja)' }}>{s.value}</div>
              <div style={{ fontSize: '0.82rem', color: 'var(--gris-medio)' }}>{s.label}</div>
            </div>
          ))}
        </div>

        {error && <div className="alert alert-error">⚠️ {error}</div>}

        {/* Tabs */}
        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem', borderBottom: '2px solid #f0f0f0', paddingBottom: '0' }}>
          {[['reservas','🗓️ Reservas'],['mesas','🪑 Mesas'],['usuarios','👤 Usuarios']].map(([id,label]) => (
            <button key={id} onClick={() => setTab(id)}
              style={{
                padding: '10px 20px', border: 'none', background: 'none', cursor: 'pointer',
                fontFamily: 'Montserrat', fontWeight: 700, fontSize: '0.9rem',
                color: tab === id ? 'var(--naranja)' : 'var(--gris-medio)',
                borderBottom: tab === id ? '3px solid var(--naranja)' : '3px solid transparent',
                marginBottom: '-2px', transition: 'all 0.2s',
              }}>
              {label}
            </button>
          ))}
        </div>

        {/* ---- TAB: RESERVAS ---- */}
        {tab === 'reservas' && (
          <div className="card">
            <div className="panel-section-title">
              Todas las reservas
              <span className="count">{reservas.length} total</span>
            </div>
            {reservas.length === 0 ? (
              <div className="empty-state"><div className="empty-icon">🗓️</div><p>No hay reservas.</p></div>
            ) : (
              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>#</th><th>Cliente</th><th>Fecha</th><th>Hora</th>
                      <th>Personas</th><th>Mesa</th><th>Estado</th><th>Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    {reservas.map(r => (
                      <tr key={r.id}>
                        <td><strong>{r.id}</strong></td>
                        <td>{r.usuario?.nombre} {r.usuario?.apellidos}</td>
                        <td>{formatFecha(r.fecha)}</td>
                        <td>{r.hora?.slice(0,5)}</td>
                        <td>{r.numeroComensales}</td>
                        <td>{r.mesa ? `#${r.mesa.numero}` : '—'}</td>
                        <td><span className={`badge badge-${r.estado.toLowerCase()}`}>{r.estado}</span></td>
                        <td>
                          <div style={{ display: 'flex', gap: '4px', flexWrap: 'wrap' }}>
                            {r.estado === 'PENDIENTE' && (
                              <button className="btn btn-success btn-sm" onClick={() => handleEstado(r.id,'CONFIRMADA')}>✔</button>
                            )}
                            {r.estado !== 'CANCELADA' && (
                              <button className="btn btn-danger btn-sm" onClick={() => handleEstado(r.id,'CANCELADA')}>✖</button>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        )}

        {/* ---- TAB: MESAS ---- */}
        {tab === 'mesas' && (
          <div className="admin-grid">
            {/* Lista mesas */}
            <div className="card">
              <div className="panel-section-title">
                Gestión de Mesas
                <span className="count">{mesas.length} mesas</span>
              </div>
              {mesas.length === 0 ? (
                <div className="empty-state"><div className="empty-icon">🪑</div><p>No hay mesas.</p></div>
              ) : (
                <div className="table-wrapper">
                  <table>
                    <thead><tr><th>Nº Mesa</th><th>Capacidad</th><th>Ubicación</th><th></th></tr></thead>
                    <tbody>
                      {mesas.map(m => (
                        <tr key={m.id}>
                          <td><strong>Mesa {m.numero}</strong></td>
                          <td>{m.capacidad} personas</td>
                          <td><span className="badge badge-disponible">{m.ubicacion}</span></td>
                          <td>
                            <button className="btn btn-danger btn-sm" onClick={() => handleEliminarMesa(m.id)}>🗑️</button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>

            {/* Crear mesa */}
            <div className="card">
              <div className="panel-section-title">Nueva Mesa</div>
              {exitoMesa && <div className="alert alert-success">{exitoMesa}</div>}
              <form onSubmit={handleCrearMesa}>
                <div className="form-group">
                  <label>Número de mesa</label>
                  <input type="number" min="1" value={formMesa.numero}
                    onChange={e => setFormMesa({...formMesa, numero: e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Capacidad (personas)</label>
                  <input type="number" min="1" max="20" value={formMesa.capacidad}
                    onChange={e => setFormMesa({...formMesa, capacidad: e.target.value})} required />
                </div>
                <div className="form-group">
                  <label>Ubicación</label>
                  <select value={formMesa.ubicacion}
                    onChange={e => setFormMesa({...formMesa, ubicacion: e.target.value})}>
                    <option value="INTERIOR">Interior</option>
                    <option value="TERRAZA">Terraza</option>
                  </select>
                </div>
                <button type="submit" className="btn btn-primary" style={{ width: '100%', justifyContent: 'center' }}>
                  + Agregar Mesa
                </button>
              </form>
            </div>
          </div>
        )}

        {/* ---- TAB: USUARIOS ---- */}
        {tab === 'usuarios' && (
          <div className="card">
            <div className="panel-section-title">
              Usuarios Registrados
              <span className="count">{usuarios.length} total</span>
            </div>
            {usuarios.length === 0 ? (
              <div className="empty-state"><div className="empty-icon">👤</div><p>No hay usuarios.</p></div>
            ) : (
              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr><th>Nombre</th><th>Email</th><th>Teléfono</th><th>Rol</th><th>Activo</th><th></th></tr>
                  </thead>
                  <tbody>
                    {usuarios.map(u => (
                      <tr key={u.id}>
                        <td><strong>{u.nombre} {u.apellidos}</strong></td>
                        <td>{u.email}</td>
                        <td>{u.telefono || '—'}</td>
                        <td><span className={`badge badge-${u.rol.toLowerCase()}`}>{u.rol}</span></td>
                        <td>{u.activo ? '✅' : '❌'}</td>
                        <td>
                          {u.activo && (
                            <button className="btn btn-danger btn-sm"
                              onClick={() => handleEliminarUsuario(u.id)}>Desactivar</button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
