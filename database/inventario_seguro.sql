-- Crea la base de datos si todavía no existe.
CREATE DATABASE IF NOT EXISTS inventario_seguro
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

-- Selecciona la base de datos sobre la que trabajaremos.
USE inventario_seguro;

-- Tabla principal de categorías.
CREATE TABLE IF NOT EXISTS categoria (
    id_categoria BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),

    CONSTRAINT pk_categoria
        PRIMARY KEY (id_categoria),

    CONSTRAINT uk_categoria_nombre
        UNIQUE (nombre)
) ENGINE = InnoDB;

-- Tabla de productos.
CREATE TABLE IF NOT EXISTS producto (
    id_producto BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255),
    stock INT NOT NULL,
    precio DECIMAL(10, 2) NOT NULL,
    fecha_registro DATE NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    id_categoria BIGINT NOT NULL,

    CONSTRAINT pk_producto
        PRIMARY KEY (id_producto),

    CONSTRAINT chk_producto_stock
        CHECK (stock >= 0),

    CONSTRAINT chk_producto_precio
        CHECK (precio >= 0),

    CONSTRAINT fk_producto_categoria
        FOREIGN KEY (id_categoria)
        REFERENCES categoria (id_categoria)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Categorías iniciales.
-- INSERT IGNORE evita duplicarlas si ejecutamos nuevamente el script.
INSERT IGNORE INTO categoria (nombre, descripcion)
VALUES
    ('Tecnología', 'Equipos y accesorios tecnológicos'),
    ('Oficina', 'Artículos utilizados en trabajos de oficina'),
    ('Limpieza', 'Productos de limpieza y mantenimiento');