-- =====================================================================
-- StockWeb: control de inventario y acceso para una tienda de cómputo
-- y accesorios tecnológicos en Lima Metropolitana.
-- Motor: SQL Server 2019 o superior. Ejecutar completo en SSMS (F5).
-- Se puede volver a ejecutar: borra y crea las tablas con datos de prueba.
-- =====================================================================

IF DB_ID('StockWebDB') IS NULL
    CREATE DATABASE StockWebDB;
GO

USE StockWebDB;
GO

DROP TABLE IF EXISTS accesos;
DROP TABLE IF EXISTS movimientos;
DROP TABLE IF EXISTS productos;
DROP TABLE IF EXISTS usuarios;
DROP TABLE IF EXISTS proveedores;
DROP TABLE IF EXISTS categorias;
GO

CREATE TABLE categorias (
    id          BIGINT IDENTITY(1,1) PRIMARY KEY,
    nombre      VARCHAR(60)  NOT NULL UNIQUE,
    descripcion VARCHAR(200) NULL
);

CREATE TABLE proveedores (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    ruc          VARCHAR(11)  NOT NULL UNIQUE,
    razon_social VARCHAR(120) NOT NULL,
    telefono     VARCHAR(20)  NULL,
    email        VARCHAR(100) NULL,
    direccion    VARCHAR(150) NULL,
    activo       BIT NOT NULL DEFAULT 1
);

CREATE TABLE productos (
    id           BIGINT IDENTITY(1,1) PRIMARY KEY,
    codigo       VARCHAR(20)   NOT NULL UNIQUE,
    nombre       VARCHAR(120)  NOT NULL,
    marca        VARCHAR(50)   NOT NULL,
    modelo       VARCHAR(60)   NULL,
    id_categoria BIGINT        NOT NULL REFERENCES categorias(id),
    id_proveedor BIGINT        NULL REFERENCES proveedores(id),
    precio       DECIMAL(10,2) NOT NULL CHECK (precio > 0),
    stock        INT           NOT NULL DEFAULT 0 CHECK (stock >= 0),
    stock_minimo INT           NOT NULL DEFAULT 5 CHECK (stock_minimo >= 0),
    activo       BIT           NOT NULL DEFAULT 1
);

CREATE TABLE usuarios (
    id              BIGINT IDENTITY(1,1) PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password        VARCHAR(100) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    rol             VARCHAR(20)  NOT NULL CHECK (rol IN ('ADMIN', 'ALMACENERO', 'VENDEDOR')),
    activo          BIT NOT NULL DEFAULT 1
);

-- Cada entrada o salida queda registrada con el stock antes y después (kardex)
CREATE TABLE movimientos (
    id             BIGINT IDENTITY(1,1) PRIMARY KEY,
    tipo           VARCHAR(10)  NOT NULL CHECK (tipo IN ('ENTRADA', 'SALIDA')),
    id_producto    BIGINT       NOT NULL REFERENCES productos(id),
    cantidad       INT          NOT NULL CHECK (cantidad > 0),
    stock_anterior INT          NOT NULL,
    stock_nuevo    INT          NOT NULL CHECK (stock_nuevo >= 0),
    fecha          DATETIME2    NOT NULL DEFAULT SYSDATETIME(),
    id_usuario     BIGINT       NOT NULL REFERENCES usuarios(id),
    motivo         VARCHAR(200) NULL,
    referencia     VARCHAR(30)  NULL
);

-- Registro de cada intento de inicio de sesión, correcto o fallido
CREATE TABLE accesos (
    id         BIGINT IDENTITY(1,1) PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL,
    id_usuario BIGINT       NULL REFERENCES usuarios(id),
    fecha      DATETIME2    NOT NULL DEFAULT SYSDATETIME(),
    exitoso    BIT          NOT NULL,
    ip         VARCHAR(45)  NULL,
    detalle    VARCHAR(100) NULL
);
GO

-- ---------------------------------------------------------------------
-- Datos de prueba
-- ---------------------------------------------------------------------

-- Usuarios de prueba, todos con contraseña 123456 (cifrada con BCrypt)
INSERT INTO usuarios (username, password, nombre_completo, rol) VALUES
('admin',    '$2a$10$fv9vr59H1/sdDw6YjzE/Nux6SFp.dE6B2FtpnuHh.UFb9heuNYmF2', 'Administrador de la tienda', 'ADMIN'),
('almacen',  '$2a$10$fv9vr59H1/sdDw6YjzE/Nux6SFp.dE6B2FtpnuHh.UFb9heuNYmF2', 'Encargado de almacén',       'ALMACENERO'),
('vendedor', '$2a$10$fv9vr59H1/sdDw6YjzE/Nux6SFp.dE6B2FtpnuHh.UFb9heuNYmF2', 'Vendedor de tienda',         'VENDEDOR');

INSERT INTO categorias (nombre, descripcion) VALUES
('Laptops',     'Laptops de oficina, estudio y gaming'),
('Monitores',   'Monitores LED e IPS'),
('Periféricos', 'Mouse, teclados y audífonos'),
('Componentes', 'Discos SSD, memorias RAM y otros'),
('Accesorios',  'Cables, mochilas y adaptadores');

INSERT INTO proveedores (ruc, razon_social, telefono, email, direccion) VALUES
('20601234561', 'Importaciones Tecnológicas del Sur S.A.C.', '014561234', 'ventas@imptecsur.pe',   'Av. Wilson 1234, Cercado de Lima'),
('20512345678', 'Distribuidora CompuLima E.I.R.L.',          '017894561', 'pedidos@compulima.pe', 'Jr. Leticia 456, Cercado de Lima'),
('20609876543', 'Periféricos Andinos S.A.C.',                '012233445', 'contacto@perandinos.pe', 'Av. Garcilaso de la Vega 890, Lima');

INSERT INTO productos (codigo, nombre, marca, modelo, id_categoria, id_proveedor, precio, stock, stock_minimo) VALUES
('LAP-001', 'Laptop 15.6" Core i5 16GB 512GB SSD',    'Lenovo',    'IdeaPad Slim 3',  1, 1, 2499.00,  8,  3),
('LAP-002', 'Laptop 15.6" Ryzen 5 8GB 512GB SSD',     'HP',        '15-fc0000',       1, 1, 1899.00,  5,  3),
('LAP-003', 'Laptop gamer 15.6" Core i7 RTX 4060',    'ASUS',      'TUF Gaming F15',  1, 2, 4999.00,  2,  2),
('MON-001', 'Monitor 24" IPS Full HD 100Hz',          'LG',        '24MR400',         2, 2,  499.00, 12,  4),
('MON-002', 'Monitor 27" curvo Full HD',              'Samsung',   'C27F390',         2, 2,  799.00,  3,  4),
('PER-001', 'Mouse inalámbrico',                      'Logitech',  'M170',            3, 3,   39.90, 40, 10),
('PER-002', 'Teclado mecánico RGB',                   'Redragon',  'Kumara K552',     3, 3,  169.00, 15,  5),
('PER-003', 'Audífonos gamer con micrófono',          'HyperX',    'Cloud Stinger 2', 3, 3,  229.00,  6,  5),
('COM-001', 'SSD NVMe 1TB',                           'Kingston',  'NV2',             4, 1,  289.00, 20,  6),
('COM-002', 'Memoria RAM 16GB DDR4 3200MHz',          'Kingston',  'Fury Beast',      4, 1,  189.00,  4,  6),
('ACC-001', 'Cable HDMI 2.0 de 2 metros',             'Genérico',  NULL,              5, 3,   19.90, 60, 15),
('ACC-002', 'Mochila para laptop 15.6"',              'Targus',    'Classic',         5, 2,   89.00, 10,  4);

-- El stock inicial queda como una entrada en el kardex, hecha por el admin el dia anterior a las 9 am
-- (asi queda antes de cualquier movimiento que se haga desde el sistema)
INSERT INTO movimientos (tipo, id_producto, cantidad, stock_anterior, stock_nuevo, fecha, id_usuario, motivo, referencia)
SELECT 'ENTRADA', p.id, p.stock, 0, p.stock,
       DATEADD(HOUR, 9, CAST(CAST(DATEADD(DAY, -1, SYSDATETIME()) AS DATE) AS DATETIME2)),
       u.id, 'Stock inicial', 'INV-INICIAL'
FROM productos p CROSS JOIN usuarios u
WHERE u.username = 'admin' AND p.stock > 0;
GO

SELECT 'categorias' AS tabla, COUNT(*) AS filas FROM categorias
UNION ALL SELECT 'proveedores', COUNT(*) FROM proveedores
UNION ALL SELECT 'productos',   COUNT(*) FROM productos
UNION ALL SELECT 'usuarios',    COUNT(*) FROM usuarios
UNION ALL SELECT 'movimientos', COUNT(*) FROM movimientos;
GO
