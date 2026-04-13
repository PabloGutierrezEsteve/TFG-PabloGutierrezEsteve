import { createContext, useContext, useState } from 'react';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => {
    const guardado = localStorage.getItem('usuario');
    return guardado ? JSON.parse(guardado) : null;
  });

  const guardarSesion = (datos) => {
    // datos viene del backend: { token, id, nombre, email, rol }
    localStorage.setItem('token', datos.token);
    localStorage.setItem('usuario', JSON.stringify({
      id: datos.id,
      nombre: datos.nombre,
      email: datos.email,
      rol: datos.rol,
    }));
    setUsuario({ id: datos.id, nombre: datos.nombre, email: datos.email, rol: datos.rol });
  };

  const cerrarSesion = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
    setUsuario(null);
  };

  const esAdmin    = () => usuario?.rol === 'ADMIN';
  const esEmpleado = () => usuario?.rol === 'EMPLEADO';
  const esCliente  = () => usuario?.rol === 'CLIENTE';

  return (
    <AuthContext.Provider value={{ usuario, guardarSesion, cerrarSesion, esAdmin, esEmpleado, esCliente }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
