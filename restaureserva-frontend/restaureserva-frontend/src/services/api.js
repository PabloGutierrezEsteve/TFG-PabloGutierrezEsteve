// Centraliza todas las llamadas al backend
const BASE_URL = 'http://localhost:8080/api';

// Devuelve las cabeceras con el token JWT si existe
const getHeaders = () => {
  const token = localStorage.getItem('token');
  return {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
};

// Maneja los errores de respuesta
const handleResponse = async (res) => {
  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.error || `Error ${res.status}`);
  }
  return res.json();
};

// ================================
// AUTH
// ================================
export const register = (datos) =>
  fetch(`${BASE_URL}/auth/register`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify(datos),
  }).then(handleResponse);

export const login = (datos) =>
  fetch(`${BASE_URL}/auth/login`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify(datos),
  }).then(handleResponse);

// Solicita recuperación de contraseña (ruta pública, sin token)
export const recuperarPassword = (email) =>
  fetch(`${BASE_URL}/auth/recuperar-password`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email }),
  }).then(handleResponse);

// Cambia la contraseña del usuario autenticado
export const cambiarPassword = (contrasenaActual, nuevaContrasena) =>
  fetch(`${BASE_URL}/auth/cambiar-password`, {
    method: 'PUT',
    headers: getHeaders(),
    body: JSON.stringify({ contrasenaActual, nuevaContrasena }),
  }).then(handleResponse);

// ================================
// RESERVAS
// ================================
export const getMisReservas = () =>
  fetch(`${BASE_URL}/reservas/mis-reservas`, { headers: getHeaders() })
    .then(handleResponse);

export const getAllReservas = () =>
  fetch(`${BASE_URL}/reservas`, { headers: getHeaders() })
    .then(handleResponse);

export const getReservasPorFecha = (fecha) =>
  fetch(`${BASE_URL}/reservas/fecha?fecha=${fecha}`, { headers: getHeaders() })
    .then(handleResponse);

export const crearReserva = (datos) =>
  fetch(`${BASE_URL}/reservas`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify(datos),
  }).then(handleResponse);

export const modificarReserva = (id, datos) =>
  fetch(`${BASE_URL}/reservas/${id}`, {
    method: 'PUT',
    headers: getHeaders(),
    body: JSON.stringify(datos),
  }).then(handleResponse);

export const cancelarReserva = (id) =>
  fetch(`${BASE_URL}/reservas/${id}`, {
    method: 'DELETE',
    headers: getHeaders(),
  }).then(handleResponse);

export const cambiarEstadoReserva = (id, estado) =>
  fetch(`${BASE_URL}/reservas/${id}/estado`, {
    method: 'PUT',
    headers: getHeaders(),
    body: JSON.stringify({ estado }),
  }).then(handleResponse);

// ================================
// MESAS
// ================================
export const getMesas = () =>
  fetch(`${BASE_URL}/mesas`, { headers: getHeaders() })
    .then(handleResponse);

export const crearMesa = (datos) =>
  fetch(`${BASE_URL}/mesas`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify(datos),
  }).then(handleResponse);

export const modificarMesa = (id, datos) =>
  fetch(`${BASE_URL}/mesas/${id}`, {
    method: 'PUT',
    headers: getHeaders(),
    body: JSON.stringify(datos),
  }).then(handleResponse);

export const eliminarMesa = (id) =>
  fetch(`${BASE_URL}/mesas/${id}`, {
    method: 'DELETE',
    headers: getHeaders(),
  }).then(handleResponse);

// ================================
// USUARIOS (admin)
// ================================
export const getUsuarios = () =>
  fetch(`${BASE_URL}/usuarios`, { headers: getHeaders() })
    .then(handleResponse);

export const eliminarUsuario = (id) =>
  fetch(`${BASE_URL}/usuarios/${id}`, {
    method: 'DELETE',
    headers: getHeaders(),
  }).then(handleResponse);

// ================================
// HORARIOS
// ================================
export const getHorarios = () =>
  fetch(`${BASE_URL}/horarios`, { headers: getHeaders() })
    .then(handleResponse);
