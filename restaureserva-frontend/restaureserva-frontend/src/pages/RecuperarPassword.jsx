import { useState } from 'react';
import { Link } from 'react-router-dom';

export default function RecuperarPassword() {
  const [email, setEmail]   = useState('');
  const [enviado, setEnviado] = useState(false);

  const handleSubmit = (e) => {
    e.preventDefault();
    // En el MVP mostramos un mensaje; en producción se enviaría un email
    setEnviado(true);
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <h2>¿Has olvidado la contraseña?</h2>
        <p className="subtitle">Nueva contraseña</p>

        {enviado ? (
          <div className="alert alert-success">
            ✅ Si ese correo está registrado, recibirás instrucciones en breve.
          </div>
        ) : (
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Correo electrónico</label>
              <input
                type="email"
                placeholder="hola@cesur.es"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
              Contraseña nueva
            </button>
          </form>
        )}

        <div className="auth-footer">
          <Link to="/login">← Volver al inicio de sesión</Link>
        </div>
      </div>
    </div>
  );
}
