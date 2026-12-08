

DROP DATABASE IF EXISTS tienda_deportiva;
CREATE DATABASE tienda_deportiva
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE tienda_deportiva;

-- ---------------------------------------------------------------------
-- Tabla: clientes
-- ---------------------------------------------------------------------
CREATE TABLE clientes (
  id_cliente     INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre         VARCHAR(50)  NOT NULL,
  apellido       VARCHAR(50)  NOT NULL,
  correo         VARCHAR(100) NOT NULL,
  contrasena     VARCHAR(255) NOT NULL,
  telefono       VARCHAR(15)  NULL,
  fecha_registro DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_clientes PRIMARY KEY (id_cliente),
  CONSTRAINT uq_clientes_correo UNIQUE (correo)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: direcciones
-- ---------------------------------------------------------------------
CREATE TABLE direcciones (
  id_direccion  INT UNSIGNED NOT NULL AUTO_INCREMENT,
  id_cliente    INT UNSIGNED NOT NULL,
  direccion     VARCHAR(100) NOT NULL,
  ciudad        VARCHAR(50)  NOT NULL,
  departamento  VARCHAR(50)  NOT NULL,
  codigo_postal VARCHAR(10)  NULL,
  CONSTRAINT pk_direcciones PRIMARY KEY (id_direccion),
  CONSTRAINT fk_direcciones_clientes FOREIGN KEY (id_cliente)
    REFERENCES clientes (id_cliente)
    ON UPDATE CASCADE
    ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: categorias
-- ---------------------------------------------------------------------
CREATE TABLE categorias (
  id_categoria INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre       VARCHAR(50)  NOT NULL,
  descripcion  VARCHAR(200) NULL,
  CONSTRAINT pk_categorias PRIMARY KEY (id_categoria),
  CONSTRAINT uq_categorias_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: productos
-- ---------------------------------------------------------------------
CREATE TABLE productos (
  id_producto  INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  id_categoria INT UNSIGNED  NOT NULL,
  nombre       VARCHAR(100)  NOT NULL,
  descripcion  VARCHAR(300)  NULL,
  marca        VARCHAR(50)   NOT NULL,
  precio       DECIMAL(10,2) NOT NULL,
  stock        INT           NOT NULL DEFAULT 0,
  imagen_url   VARCHAR(255)  NULL,
  activo       TINYINT(1)    NOT NULL DEFAULT 1,
  CONSTRAINT pk_productos PRIMARY KEY (id_producto),
  CONSTRAINT fk_productos_categorias FOREIGN KEY (id_categoria)
    REFERENCES categorias (id_categoria)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT ck_productos_precio CHECK (precio > 0),
  CONSTRAINT ck_productos_stock CHECK (stock >= 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: pedidos
-- ---------------------------------------------------------------------
CREATE TABLE pedidos (
  id_pedido    INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  id_cliente   INT UNSIGNED  NOT NULL,
  id_direccion INT UNSIGNED  NOT NULL,
  fecha_pedido DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  estado       ENUM('pendiente','pagado','enviado','entregado','cancelado')
               NOT NULL DEFAULT 'pendiente',
  total        DECIMAL(12,2) NOT NULL DEFAULT 0,
  CONSTRAINT pk_pedidos PRIMARY KEY (id_pedido),
  CONSTRAINT fk_pedidos_clientes FOREIGN KEY (id_cliente)
    REFERENCES clientes (id_cliente)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT fk_pedidos_direcciones FOREIGN KEY (id_direccion)
    REFERENCES direcciones (id_direccion)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT ck_pedidos_total CHECK (total >= 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: detalle_pedido
-- ---------------------------------------------------------------------
CREATE TABLE detalle_pedido (
  id_detalle      INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  id_pedido       INT UNSIGNED  NOT NULL,
  id_producto     INT UNSIGNED  NOT NULL,
  cantidad        INT           NOT NULL,
  precio_unitario DECIMAL(10,2) NOT NULL,
  CONSTRAINT pk_detalle_pedido PRIMARY KEY (id_detalle),
  CONSTRAINT uq_detalle_pedido_producto UNIQUE (id_pedido, id_producto),
  CONSTRAINT fk_detalle_pedidos FOREIGN KEY (id_pedido)
    REFERENCES pedidos (id_pedido)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_detalle_productos FOREIGN KEY (id_producto)
    REFERENCES productos (id_producto)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0),
  CONSTRAINT ck_detalle_precio CHECK (precio_unitario > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Tabla: pagos
-- ---------------------------------------------------------------------
CREATE TABLE pagos (
  id_pago     INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  id_pedido   INT UNSIGNED  NOT NULL,
  metodo_pago ENUM('tarjeta','pse','efectivo','transferencia') NOT NULL,
  monto       DECIMAL(12,2) NOT NULL,
  estado      ENUM('pendiente','aprobado','rechazado') NOT NULL DEFAULT 'pendiente',
  fecha_pago  DATETIME      NULL,
  CONSTRAINT pk_pagos PRIMARY KEY (id_pago),
  CONSTRAINT uq_pagos_pedido UNIQUE (id_pedido),
  CONSTRAINT fk_pagos_pedidos FOREIGN KEY (id_pedido)
    REFERENCES pedidos (id_pedido)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
  CONSTRAINT ck_pagos_monto CHECK (monto > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Índices adicionales para acelerar consultas frecuentes
-- (las llaves foráneas ya generan sus propios índices en InnoDB)
-- ---------------------------------------------------------------------
CREATE INDEX idx_productos_nombre ON productos (nombre);
CREATE INDEX idx_productos_marca  ON productos (marca);
CREATE INDEX idx_pedidos_fecha    ON pedidos (fecha_pedido);
CREATE INDEX idx_pedidos_estado   ON pedidos (estado);
CREATE INDEX idx_clientes_apellido ON clientes (apellido, nombre);

-- ---------------------------------------------------------------------
-- Verificación
-- ---------------------------------------------------------------------
SHOW TABLES;

-- ########## DATOS INICIALES ##########
-- =====================================================================
-- Evidencia GA6-220501096-AA2-EV03
-- Script 02: Datos iniciales de prueba
-- Ejecutar después del script 01.
-- =====================================================================

INSERT INTO categorias (nombre, descripcion) VALUES
('Calzado',            'Tenis y guayos para running, fútbol y entrenamiento'),
('Ropa deportiva',     'Camisetas, pantalonetas y prendas de entrenamiento'),
('Accesorios',         'Guantes, botellas, maletas y demás accesorios'),
('Equipos y balones',  'Balones y equipos para diferentes deportes');

INSERT INTO productos (id_categoria, nombre, descripcion, marca, precio, stock, imagen_url) VALUES
(1, 'Tenis Running Pegasus',   'Tenis de running con amortiguación', 'Nike',         329900.00, 25, 'img/tenis_pegasus.jpg'),
(1, 'Guayos Fútbol Predator',  'Guayos para césped natural',         'Adidas',       289900.00, 15, 'img/guayos_predator.jpg'),
(2, 'Camiseta Dry-Fit',        'Camiseta transpirable de secado rápido', 'Puma',      79900.00, 50, 'img/camiseta_dryfit.jpg'),
(2, 'Pantaloneta Deportiva',   'Pantaloneta ligera con bolsillos',   'Under Armour',  69900.00, 40, 'img/pantaloneta.jpg'),
(4, 'Balón de Fútbol N5',      'Balón oficial tamaño 5',             'Golty',         89900.00, 30, 'img/balon_futbol.jpg'),
(3, 'Guantes de Gimnasio',     'Guantes con protección de muñeca',   'Reebok',        39900.00, 60, 'img/guantes_gym.jpg'),
(3, 'Botella Térmica 750 ml',  'Botella de acero inoxidable',        'Adidas',        45900.00, 80, 'img/botella_750.jpg'),
(4, 'Balón de Baloncesto',     'Balón tamaño 7 para interior y exterior', 'Spalding', 119900.00, 20, 'img/balon_basket.jpg');

INSERT INTO clientes (nombre, apellido, correo, contrasena, telefono) VALUES
('Carlos', 'Ramírez', 'carlos.ramirez@correo.com', '$2y$10$hashDeEjemploCarlos0000000000000000000000000000000', '3001234567'),
('Laura',  'Gómez',   'laura.gomez@correo.com',    '$2y$10$hashDeEjemploLaura00000000000000000000000000000000', '3109876543'),
('Andrés', 'Pérez',   'andres.perez@correo.com',   '$2y$10$hashDeEjemploAndres0000000000000000000000000000000', NULL);

INSERT INTO direcciones (id_cliente, direccion, ciudad, departamento, codigo_postal) VALUES
(1, 'Calle 50 # 45-20',   'Itagüí',   'Antioquia', '055412'),
(2, 'Carrera 43A # 10-15', 'Medellín', 'Antioquia', '050021'),
(3, 'Calle 30 # 20-10',   'Envigado', 'Antioquia', NULL);

INSERT INTO pedidos (id_cliente, id_direccion, fecha_pedido, estado, total) VALUES
(1, 1, '2026-11-01 10:15:00', 'entregado', 489700.00),
(2, 2, '2026-11-05 15:40:00', 'pagado',    129800.00),
(3, 3, '2026-11-10 09:05:00', 'pendiente', 211700.00);

INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_unitario) VALUES
(1, 1, 1, 329900.00),
(1, 3, 2,  79900.00),
(2, 5, 1,  89900.00),
(2, 6, 1,  39900.00),
(3, 8, 1, 119900.00),
(3, 7, 2,  45900.00);

INSERT INTO pagos (id_pedido, metodo_pago, monto, estado, fecha_pago) VALUES
(1, 'tarjeta',       489700.00, 'aprobado',  '2026-11-01 10:18:00'),
(2, 'pse',           129800.00, 'aprobado',  '2026-11-05 15:43:00'),
(3, 'transferencia', 211700.00, 'pendiente', NULL);

-- ########## VISTAS Y CONSULTAS ##########
-- =====================================================================
-- Evidencia GA6-220501096-AA2-EV03
-- Script 03: Vistas y consultas de verificación
-- Ejecutar después de los scripts 01 y 02.
-- =====================================================================

-- ---------------------------------------------------------------------
-- Vista: detalle completo de los pedidos
-- ---------------------------------------------------------------------
CREATE OR REPLACE VIEW v_detalle_pedidos AS
SELECT p.id_pedido,
       p.fecha_pedido,
       p.estado,
       CONCAT(c.nombre, ' ', c.apellido) AS cliente,
       pr.nombre                         AS producto,
       d.cantidad,
       d.precio_unitario,
       d.cantidad * d.precio_unitario    AS subtotal
FROM pedidos p
JOIN clientes c        ON c.id_cliente  = p.id_cliente
JOIN detalle_pedido d  ON d.id_pedido   = p.id_pedido
JOIN productos pr      ON pr.id_producto = d.id_producto;

-- ---------------------------------------------------------------------
-- Consultas de verificación
-- ---------------------------------------------------------------------

-- 1. Catálogo de productos con su categoría
SELECT pr.id_producto, pr.nombre, pr.marca, ca.nombre AS categoria, pr.precio, pr.stock
FROM productos pr
JOIN categorias ca ON ca.id_categoria = pr.id_categoria
ORDER BY ca.nombre, pr.nombre;

-- 2. Pedidos de cada cliente con su dirección de envío
SELECT CONCAT(c.nombre, ' ', c.apellido) AS cliente,
       p.id_pedido, p.fecha_pedido, p.estado, p.total,
       d.direccion, d.ciudad
FROM pedidos p
JOIN clientes c    ON c.id_cliente   = p.id_cliente
JOIN direcciones d ON d.id_direccion = p.id_direccion;

-- 3. Detalle de los pedidos (usa la vista)
SELECT * FROM v_detalle_pedidos ORDER BY id_pedido;

-- 4. Verificar que el total de cada pedido coincide con la suma de su detalle
SELECT p.id_pedido, p.total AS total_registrado,
       SUM(d.cantidad * d.precio_unitario) AS total_calculado
FROM pedidos p
JOIN detalle_pedido d ON d.id_pedido = p.id_pedido
GROUP BY p.id_pedido, p.total;

-- 5. Ventas por categoría (solo pedidos pagados, enviados o entregados)
SELECT ca.nombre AS categoria, SUM(d.cantidad) AS unidades,
       SUM(d.cantidad * d.precio_unitario) AS ventas
FROM detalle_pedido d
JOIN pedidos p     ON p.id_pedido    = d.id_pedido
JOIN productos pr  ON pr.id_producto = d.id_producto
JOIN categorias ca ON ca.id_categoria = pr.id_categoria
WHERE p.estado IN ('pagado','enviado','entregado')
GROUP BY ca.nombre;

-- 6. Productos con stock bajo (menos de 20 unidades)
SELECT nombre, marca, stock FROM productos WHERE stock < 20;

-- 7. Conteo de registros por tabla
SELECT 'clientes' AS tabla, COUNT(*) AS registros FROM clientes
UNION ALL SELECT 'direcciones',    COUNT(*) FROM direcciones
UNION ALL SELECT 'categorias',     COUNT(*) FROM categorias
UNION ALL SELECT 'productos',      COUNT(*) FROM productos
UNION ALL SELECT 'pedidos',        COUNT(*) FROM pedidos
UNION ALL SELECT 'detalle_pedido', COUNT(*) FROM detalle_pedido
UNION ALL SELECT 'pagos',          COUNT(*) FROM pagos;


