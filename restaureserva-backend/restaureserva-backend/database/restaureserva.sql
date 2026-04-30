-- ============================================================
-- restaureserva.sql
-- Script completo para crear la base de datos de RestauReserva.
-- Importar en phpMyAdmin antes de arrancar el backend.
-- ============================================================

CREATE DATABASE IF NOT EXISTS restaureserva
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE restaureserva;

-- ============================================================
-- TABLA: usuarios
-- ============================================================
CREATE TABLE IF NOT EXISTS usuarios (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(100)  NOT NULL,
    apellidos       VARCHAR(150)  NOT NULL,
    email           VARCHAR(150)  NOT NULL UNIQUE,
    contrasena      VARCHAR(255)  NOT NULL,
    telefono        VARCHAR(20),
    rol             ENUM('CLIENTE','EMPLEADO','ADMIN') NOT NULL DEFAULT 'CLIENTE',
    fecha_registro  DATETIME DEFAULT CURRENT_TIMESTAMP,
    activo          TINYINT(1)   NOT NULL DEFAULT 1
);

-- ============================================================
-- TABLA: mesas
-- ============================================================
CREATE TABLE IF NOT EXISTS mesas (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero      INT NOT NULL UNIQUE,
    capacidad   INT NOT NULL,
    ubicacion   ENUM('INTERIOR','TERRAZA') NOT NULL DEFAULT 'INTERIOR',
    activa      TINYINT(1) NOT NULL DEFAULT 1
);

-- ============================================================
-- TABLA: horarios
-- ============================================================
CREATE TABLE IF NOT EXISTS horarios (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    dia_semana      VARCHAR(20) NOT NULL,
    hora_apertura   TIME NOT NULL,
    hora_cierre     TIME NOT NULL,
    activo          TINYINT(1) NOT NULL DEFAULT 1
);

-- ============================================================
-- TABLA: reservas
-- ============================================================
CREATE TABLE IF NOT EXISTS reservas (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha               DATE        NOT NULL,
    hora                TIME        NOT NULL,
    numero_comensales   INT         NOT NULL,
    estado              ENUM('PENDIENTE','CONFIRMADA','CANCELADA') NOT NULL DEFAULT 'PENDIENTE',
    observaciones       TEXT,
    fecha_creacion      DATETIME    DEFAULT CURRENT_TIMESTAMP,
    id_usuario          BIGINT      NOT NULL,
    id_mesa             BIGINT,
    CONSTRAINT fk_reserva_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios(id),
    CONSTRAINT fk_reserva_mesa    FOREIGN KEY (id_mesa)    REFERENCES mesas(id)
);

-- ============================================================
-- DATOS DE EJEMPLO
-- ============================================================

-- Usuarios (contraseñas encriptadas con BCrypt, todas son "123456")
INSERT INTO usuarios (nombre, apellidos, email, contrasena, telefono, rol) VALUES
('Admin',    'RestauReserva', 'admin@restaureserva.com',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '600000001', 'ADMIN'),
('Carlos',   'López García',  'empleado@restaureserva.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '600000002', 'EMPLEADO'),
('Pablo',    'Gutiérrez',     'pablo@test.com',             '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '600000003', 'CLIENTE'),
('María',    'Sánchez Ruiz',  'maria@test.com',             '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '600000004', 'CLIENTE');

-- Mesas
INSERT INTO mesas (numero, capacidad, ubicacion) VALUES
(1,  2,  'INTERIOR'),
(2,  2,  'INTERIOR'),
(3,  4,  'INTERIOR'),
(4,  4,  'INTERIOR'),
(5,  4,  'INTERIOR'),
(6,  6,  'INTERIOR'),
(7,  6,  'INTERIOR'),
(8,  8,  'INTERIOR'),
(9,  2,  'TERRAZA'),
(10, 4,  'TERRAZA'),
(11, 4,  'TERRAZA'),
(12, 6,  'TERRAZA');

-- Horarios (lunes a domingo, cerrado domingos)
INSERT INTO horarios (dia_semana, hora_apertura, hora_cierre, activo) VALUES
('lunes',     '13:00', '23:00', 1),
('martes',    '13:00', '23:00', 1),
('miércoles', '13:00', '23:00', 1),
('jueves',    '13:00', '23:30', 1),
('viernes',   '13:00', '00:00', 1),
('sábado',    '12:30', '00:00', 1),
('domingo',   '00:00', '00:00', 0);  -- cerrado

-- Reservas de ejemplo
INSERT INTO reservas (fecha, hora, numero_comensales, estado, observaciones, id_usuario, id_mesa) VALUES
(DATE_ADD(CURDATE(), INTERVAL 2 DAY),  '14:00', 2, 'CONFIRMADA', 'Aniversario',           3, 1),
(DATE_ADD(CURDATE(), INTERVAL 3 DAY),  '21:00', 4, 'PENDIENTE',  'Sin gluten',            3, 3),
(DATE_ADD(CURDATE(), INTERVAL 5 DAY),  '14:30', 6, 'PENDIENTE',  NULL,                    4, 6),
(DATE_ADD(CURDATE(), INTERVAL -3 DAY), '20:00', 2, 'CANCELADA',  'Cancelada por cliente', 4, 2);
