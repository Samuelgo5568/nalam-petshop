-- ============================================================
-- Sistema de gestión de servicios Nalam Pet Shop
-- Base de datos: nalam_petshop
-- Motor: InnoDB | Juego de caracteres: utf8mb4
-- Motor probado: MariaDB 10.4 (XAMPP), compatible con MySQL 8
--
-- ADVERTENCIA: este script elimina la base nalam_petshop si ya
-- existe y la vuelve a crear. Úselo solo en el entorno local.
-- ============================================================

DROP DATABASE IF EXISTS nalam_petshop;

CREATE DATABASE nalam_petshop
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE nalam_petshop;

SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 1. ROL
-- ------------------------------------------------------------
CREATE TABLE rol (
  id_rol      INT         NOT NULL AUTO_INCREMENT,
  nombre_rol  VARCHAR(30) NOT NULL,
  CONSTRAINT pk_rol PRIMARY KEY (id_rol),
  CONSTRAINT uq_rol_nombre UNIQUE (nombre_rol)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 2. CLIENTE
-- Se agregan identificacion y apellidos, solicitados en los
-- objetivos del proyecto.
-- ------------------------------------------------------------
CREATE TABLE cliente (
  id_cliente      INT          NOT NULL AUTO_INCREMENT,
  identificacion  VARCHAR(20)  NOT NULL,
  nombre          VARCHAR(80)  NOT NULL,
  apellidos       VARCHAR(80)  NOT NULL,
  telefono        VARCHAR(20)  NOT NULL,
  direccion       VARCHAR(120) NULL,
  correo          VARCHAR(100) NULL,
  CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
  CONSTRAINT uq_cliente_identificacion UNIQUE (identificacion),
  CONSTRAINT uq_cliente_correo UNIQUE (correo)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 3. USUARIO
-- id_cliente permite vincular una cuenta con rol Cliente con
-- su ficha de cliente. Es opcional y único.
-- ------------------------------------------------------------
CREATE TABLE usuario (
  id_usuario  INT          NOT NULL AUTO_INCREMENT,
  nombre      VARCHAR(80)  NOT NULL,
  correo      VARCHAR(100) NOT NULL,
  contrasena  VARCHAR(255) NOT NULL,
  id_rol      INT          NOT NULL,
  id_cliente  INT          NULL,
  CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
  CONSTRAINT uq_usuario_correo UNIQUE (correo),
  CONSTRAINT uq_usuario_cliente UNIQUE (id_cliente),
  CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol)
    REFERENCES rol (id_rol)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_usuario_cliente FOREIGN KEY (id_cliente)
    REFERENCES cliente (id_cliente)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 4. MASCOTA
-- ------------------------------------------------------------
CREATE TABLE mascota (
  id_mascota      INT         NOT NULL AUTO_INCREMENT,
  nombre_mascota  VARCHAR(50) NOT NULL,
  especie         VARCHAR(30) NOT NULL,
  raza            VARCHAR(50) NULL,
  edad            INT         NULL,
  id_cliente      INT         NOT NULL,
  CONSTRAINT pk_mascota PRIMARY KEY (id_mascota),
  CONSTRAINT ck_mascota_edad CHECK (edad IS NULL OR edad >= 0),
  CONSTRAINT fk_mascota_cliente FOREIGN KEY (id_cliente)
    REFERENCES cliente (id_cliente)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 5. TIPO_SERVICIO
-- ------------------------------------------------------------
CREATE TABLE tipo_servicio (
  id_tipo_servicio  INT           NOT NULL AUTO_INCREMENT,
  nombre_servicio   VARCHAR(60)   NOT NULL,
  descripcion       VARCHAR(255)  NULL,
  precio_base       DECIMAL(10,2) NOT NULL,
  CONSTRAINT pk_tipo_servicio PRIMARY KEY (id_tipo_servicio),
  CONSTRAINT uq_tipo_servicio_nombre UNIQUE (nombre_servicio),
  CONSTRAINT ck_tipo_servicio_precio CHECK (precio_base >= 0)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 6. SERVICIO_REALIZADO
-- ------------------------------------------------------------
CREATE TABLE servicio_realizado (
  id_servicio_realizado  INT          NOT NULL AUTO_INCREMENT,
  fecha_hora             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  observaciones          VARCHAR(255) NULL,
  id_mascota             INT          NOT NULL,
  id_usuario             INT          NOT NULL,
  id_tipo_servicio       INT          NOT NULL,
  CONSTRAINT pk_servicio_realizado PRIMARY KEY (id_servicio_realizado),
  CONSTRAINT fk_servicio_mascota FOREIGN KEY (id_mascota)
    REFERENCES mascota (id_mascota)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_servicio_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario (id_usuario)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_servicio_tipo FOREIGN KEY (id_tipo_servicio)
    REFERENCES tipo_servicio (id_tipo_servicio)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 7. COMPROBANTE
-- ------------------------------------------------------------
CREATE TABLE comprobante (
  id_comprobante         INT           NOT NULL AUTO_INCREMENT,
  fecha_emision          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  total_pagado           DECIMAL(10,2) NOT NULL,
  id_servicio_realizado  INT           NOT NULL,
  CONSTRAINT pk_comprobante PRIMARY KEY (id_comprobante),
  CONSTRAINT ck_comprobante_total CHECK (total_pagado >= 0),
  CONSTRAINT fk_comprobante_servicio FOREIGN KEY (id_servicio_realizado)
    REFERENCES servicio_realizado (id_servicio_realizado)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Índices de apoyo para las consultas más frecuentes
CREATE INDEX idx_cliente_nombre ON cliente (nombre, apellidos);
CREATE INDEX idx_servicio_fecha ON servicio_realizado (fecha_hora);

-- ============================================================
-- DATOS DE PRUEBA
-- ============================================================

-- Seis roles del sistema
INSERT INTO rol (id_rol, nombre_rol) VALUES
  (1, 'Administrador'),
  (2, 'Recepcionista'),
  (3, 'Estilista'),
  (4, 'Encargado de Servicios'),
  (5, 'Cajero'),
  (6, 'Cliente');

-- Cuatro clientes
INSERT INTO cliente
  (id_cliente, identificacion, nombre, apellidos, telefono, direccion, correo)
VALUES
  (1, '1032456789', 'Daniela',  'Pérez Montaño',   '3186549870', 'Carrera 56 # 9-30, Cali',      'daniela.perez@correo.com'),
  (2, '1145678901', 'Carolina', 'Gómez Salazar',   '3001112233', 'Calle 13 # 50-20, Cali',        'carolina.gomez@correo.com'),
  (3, '1098765432', 'Andrés',   'Ramírez Ospina',  '3125557788', 'Avenida 6N # 23-10, Cali',      'andres.ramirez@correo.com'),
  (4, '1012345678', 'Valentina','Torres Muñoz',    '3154448899', 'Carrera 100 # 11-45, Cali',     'valentina.torres@correo.com');

-- Un usuario de prueba por cada rol.
-- Las contraseñas se guardan con SHA2(..., 256), igual que en el documento.
INSERT INTO usuario
  (id_usuario, nombre, correo, contrasena, id_rol, id_cliente)
VALUES
  (1, 'Administrador Nalam',  'admin@nalam.com',      SHA2('Admin123', 256),     1, NULL),
  (2, 'Recepción Nalam',      'recepcion@nalam.com',  SHA2('Recepcion123', 256), 2, NULL),
  (3, 'Carlos Estilista',     'estilista@nalam.com',  SHA2('Estilista123', 256), 3, NULL),
  (4, 'Encargado de Servicios','servicios@nalam.com', SHA2('Servicios123', 256), 4, NULL),
  (5, 'Laura Gómez',          'laura@nalam.com',      SHA2('Caja2026', 256),     5, NULL),
  (6, 'Daniela Pérez',        'cliente@nalam.com',    SHA2('Cliente123', 256),   6, 1);

-- Cinco mascotas
INSERT INTO mascota
  (id_mascota, nombre_mascota, especie, raza, edad, id_cliente)
VALUES
  (1, 'Bruno', 'Perro', 'Labrador',         3, 1),
  (2, 'Luna',  'Perro', 'Beagle',            2, 1),
  (3, 'Milo',  'Gato',  'Criollo',           1, 2),
  (4, 'Max',   'Perro', 'Golden Retriever',  4, 3),
  (5, 'Nala',  'Perro', 'Poodle francés',    2, 4);

-- Cinco tipos de servicio
INSERT INTO tipo_servicio
  (id_tipo_servicio, nombre_servicio, descripcion, precio_base)
VALUES
  (1, 'Baño básico',    'Baño con shampoo y secado',                              25000.00),
  (2, 'Baño y corte',   'Baño, corte de pelo y secado',                           45000.00),
  (3, 'Corte de uñas',  'Corte y limpieza de uñas',                               12000.00),
  (4, 'Deslanado',      'Retiro de pelo muerto con herramienta especializada',    35000.00),
  (5, 'Baño medicado',  'Baño con shampoo medicado para piel sensible',           30000.00);

-- Cinco servicios realizados
INSERT INTO servicio_realizado
  (id_servicio_realizado, fecha_hora, observaciones, id_mascota, id_usuario, id_tipo_servicio)
VALUES
  (1, '2026-10-20 10:00:00', 'Pelaje en buen estado',                              1, 3, 1),
  (2, '2026-10-21 11:30:00', 'Se realizó el corte según lo solicitado',            2, 3, 2),
  (3, '2026-10-22 09:15:00', 'Gato tranquilo durante el corte',                    3, 3, 3),
  (4, '2026-10-23 14:00:00', 'Se recomienda deslanado en la próxima visita',       4, 3, 4),
  (5, '2026-10-24 16:45:00', 'Piel sensible, sin irritación',                      5, 3, 5);

-- Cinco comprobantes. El comprobante 2 tiene un descuento:
-- el precio base era 45000 y se cobraron 40000.
INSERT INTO comprobante
  (id_comprobante, fecha_emision, total_pagado, id_servicio_realizado)
VALUES
  (1, '2026-10-20 10:05:00', 25000.00, 1),
  (2, '2026-10-21 12:00:00', 40000.00, 2),
  (3, '2026-10-22 09:30:00', 12000.00, 3),
  (4, '2026-10-23 14:30:00', 35000.00, 4),
  (5, '2026-10-24 17:00:00', 30000.00, 5);

-- ============================================================
-- VERIFICACIÓN RÁPIDA
-- ============================================================
SELECT 'roles'             AS tabla, COUNT(*) AS registros FROM rol
UNION ALL SELECT 'clientes',           COUNT(*) FROM cliente
UNION ALL SELECT 'usuarios',           COUNT(*) FROM usuario
UNION ALL SELECT 'mascotas',           COUNT(*) FROM mascota
UNION ALL SELECT 'tipos_servicio',     COUNT(*) FROM tipo_servicio
UNION ALL SELECT 'servicios',          COUNT(*) FROM servicio_realizado
UNION ALL SELECT 'comprobantes',       COUNT(*) FROM comprobante;

-- Historial completo de la clienta Daniela Pérez (id_cliente = 1)
SELECT c.nombre AS cliente, c.apellidos, m.nombre_mascota, s.fecha_hora,
       t.nombre_servicio, cp.total_pagado
FROM cliente c
INNER JOIN mascota m            ON m.id_cliente = c.id_cliente
INNER JOIN servicio_realizado s ON s.id_mascota = m.id_mascota
INNER JOIN tipo_servicio t      ON t.id_tipo_servicio = s.id_tipo_servicio
LEFT JOIN comprobante cp        ON cp.id_servicio_realizado = s.id_servicio_realizado
WHERE c.id_cliente = 1
ORDER BY s.fecha_hora;
