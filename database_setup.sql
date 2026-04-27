-- Script de creaci\u00f3n de base de datos para Sistema de Gesti\u00f3n de Inventarios
-- Base de Datos: gestion_inventarios

CREATE DATABASE IF NOT EXISTS gestion_inventarios;
USE gestion_inventarios;

-- Tabla: proveedores
CREATE TABLE IF NOT EXISTS proveedores (
    id_proveedor BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    contacto VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    email VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: productos
CREATE TABLE IF NOT EXISTS productos (
    id_producto BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion LONGTEXT,
    precio DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    id_proveedor BIGINT NOT NULL,
    CONSTRAINT fk_productos_proveedores FOREIGN KEY (id_proveedor) 
        REFERENCES proveedores(id_proveedor)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: clientes
CREATE TABLE IF NOT EXISTS clientes (
    id_cliente BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    direccion LONGTEXT NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: pedidos
CREATE TABLE IF NOT EXISTS pedidos (
    id_pedido BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente BIGINT NOT NULL,
    fecha_pedido DATETIME NOT NULL,
    estado VARCHAR(50) NOT NULL DEFAULT 'pendiente',
    CONSTRAINT fk_pedidos_clientes FOREIGN KEY (id_cliente) 
        REFERENCES clientes(id_cliente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: detalles_pedido
CREATE TABLE IF NOT EXISTS detalles_pedido (
    id_detalle BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_pedido BIGINT NOT NULL,
    id_producto BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_detalles_pedidos FOREIGN KEY (id_pedido) 
        REFERENCES pedidos(id_pedido),
    CONSTRAINT fk_detalles_productos FOREIGN KEY (id_producto) 
        REFERENCES productos(id_producto)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: historial_entregas
CREATE TABLE IF NOT EXISTS historial_entregas (
    id_entrega BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_pedido BIGINT NOT NULL,
    fecha_entrega DATETIME NOT NULL,
    estado_entrega VARCHAR(50) NOT NULL,
    observaciones LONGTEXT,
    CONSTRAINT fk_entregas_pedidos FOREIGN KEY (id_pedido) 
        REFERENCES pedidos(id_pedido)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ===== DATOS DE PRUEBA =====

-- Insertar proveedores de ejemplo
INSERT INTO proveedores (nombre, contacto, telefono, email) VALUES 
('Proveedor ABC', 'Juan P\u00e9rez', '3001234567', 'juan@proveedorabc.com'),
('Distribuidor XYZ', 'Mar\u00eda Garc\u00eda', '3007654321', 'maria@distribuidorxyz.com'),
('Suministros Locales', 'Carlos L\u00f3pez', '3005551234', 'carlos@suministroslocales.com');

-- Insertar productos de ejemplo
INSERT INTO productos (nombre, descripcion, precio, stock, id_proveedor) VALUES 
('Laptop Dell', 'Laptop Dell Inspiron 15, Procesador Intel i5, 8GB RAM', 1200000, 15, 1),
('Monitor Samsung', 'Monitor Samsung 24 pulgadas Full HD', 450000, 25, 1),
('Mouse Logitech', 'Mouse inal\u00e1mbrico Logitech MX Master 3', 150000, 50, 2),
('Teclado Mec\u00e1nico', 'Teclado mec\u00e1nico RGB', 250000, 30, 2),
('Cable HDMI', 'Cable HDMI 2.0 de 2 metros', 25000, 100, 3),
('Hub USB', 'Hub USB 3.0 con 4 puertos', 80000, 40, 3);

-- Insertar clientes de ejemplo
INSERT INTO clientes (nombre, direccion, telefono, email) VALUES 
('Empresa TechStore', 'Calle 50 No 10-20, Bogot\u00e1', '3001112222', 'contacto@techstore.com'),
('Negocio Software', 'Carrera 7 No 100-50, Bogot\u00e1', '3003334444', 'gerencia@negosoftware.com'),
('Tienda de Computadoras', 'Avenida Jimenez No 5-40, Bogot\u00e1', '3005556666', 'info@tiendacomputadoras.com');

-- Insertar pedidos de ejemplo
INSERT INTO pedidos (id_cliente, fecha_pedido, estado) VALUES 
(1, '2024-04-20 10:30:00', 'pendiente'),
(1, '2024-04-19 14:45:00', 'en proceso'),
(2, '2024-04-18 09:15:00', 'entregado'),
(3, '2024-04-17 16:20:00', 'pendiente');

-- Insertar detalles de pedidos de ejemplo
INSERT INTO detalles_pedido (id_pedido, id_producto, cantidad, precio_unitario) VALUES 
(1, 1, 2, 1200000),
(1, 3, 5, 150000),
(2, 2, 3, 450000),
(3, 5, 10, 25000),
(4, 4, 2, 250000);

-- Insertar historial de entregas de ejemplo
INSERT INTO historial_entregas (id_pedido, fecha_entrega, estado_entrega, observaciones) VALUES 
(2, '2024-04-20 08:00:00', 'en proceso', 'Pedido en proceso de empaque'),
(3, '2024-04-18 14:00:00', 'entregado', 'Entregado exitosamente al cliente'),
(3, '2024-04-18 18:30:00', 'entregado', 'Confirmaci\u00f3n de recepci\u00f3n por cliente');

-- Crear \u00edndices para optimizar b\u00fasquedas
CREATE INDEX idx_productos_proveedor ON productos(id_proveedor);
CREATE INDEX idx_pedidos_cliente ON pedidos(id_cliente);
CREATE INDEX idx_pedidos_estado ON pedidos(estado);
CREATE INDEX idx_detalles_pedido ON detalles_pedido(id_pedido);
CREATE INDEX idx_detalles_producto ON detalles_pedido(id_producto);
CREATE INDEX idx_entregas_pedido ON historial_entregas(id_pedido);
CREATE INDEX idx_entregas_estado ON historial_entregas(estado_entrega);

-- Mostrar resultado
SELECT 'Base de datos creada exitosamente' AS status;
SELECT 'Proveedores: ' AS tabla, COUNT(*) AS cantidad FROM proveedores;
SELECT 'Productos: ' AS tabla, COUNT(*) AS cantidad FROM productos;
SELECT 'Clientes: ' AS tabla, COUNT(*) AS cantidad FROM clientes;
SELECT 'Pedidos: ' AS tabla, COUNT(*) AS cantidad FROM pedidos;
SELECT 'Detalles de Pedidos: ' AS tabla, COUNT(*) AS cantidad FROM detalles_pedido;
SELECT 'Entregas: ' AS tabla, COUNT(*) AS cantidad FROM historial_entregas;
