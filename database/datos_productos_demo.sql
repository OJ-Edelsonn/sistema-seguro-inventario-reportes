-- Carga reproducible de 30 productos de demostracion.
-- Puede ejecutarse varias veces: los productos existentes no se duplican.

SET NAMES utf8mb4;

USE inventario_seguro;

START TRANSACTION;

-- Asegura que las categorias utilizadas por los productos existan.
INSERT IGNORE INTO categoria (nombre, descripcion)
VALUES
    ('Tecnología', 'Equipos y accesorios tecnológicos'),
    ('Oficina', 'Artículos utilizados en trabajos de oficina'),
    ('Limpieza', 'Productos de limpieza y mantenimiento');

DROP TEMPORARY TABLE IF EXISTS carga_productos;

CREATE TEMPORARY TABLE carga_productos (
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255),
    stock INT NOT NULL,
    precio DECIMAL(10, 2) NOT NULL,
    estado BOOLEAN NOT NULL,
    categoria_nombre VARCHAR(100) NOT NULL
);

-- Diez productos de Tecnologia.
INSERT INTO carga_productos
    (nombre, descripcion, stock, precio, estado, categoria_nombre)
VALUES
    ('Laptop Lenovo IdeaPad', 'Laptop con procesador Ryzen 5 y 16 GB de memoria RAM', 8, 2499.90, TRUE, 'Tecnología'),
    ('Monitor LG 24 pulgadas', 'Monitor Full HD con conexión HDMI', 6, 649.90, TRUE, 'Tecnología'),
    ('Teclado Logitech K120', 'Teclado USB en español', 15, 59.90, TRUE, 'Tecnología'),
    ('Mouse Logitech M170', 'Mouse inalámbrico con receptor USB', 4, 69.90, TRUE, 'Tecnología'),
    ('Webcam HD 1080p', 'Cámara web con micrófono integrado', 5, 129.90, TRUE, 'Tecnología'),
    ('Disco SSD 1 TB', 'Unidad de almacenamiento SSD SATA', 7, 289.90, TRUE, 'Tecnología'),
    ('Memoria USB 64 GB', 'Memoria USB 3.0 de alta velocidad', 20, 39.90, TRUE, 'Tecnología'),
    ('Audífonos con micrófono', 'Audífonos USB para videollamadas', 3, 89.90, TRUE, 'Tecnología'),
    ('Router WiFi 6', 'Router inalámbrico de doble banda', 4, 219.90, TRUE, 'Tecnología'),
    ('Impresora Epson EcoTank', 'Impresora multifuncional con sistema continuo', 2, 899.90, TRUE, 'Tecnología');

-- Diez productos de Oficina.
INSERT INTO carga_productos
    (nombre, descripcion, stock, precio, estado, categoria_nombre)
VALUES
    ('Papel bond A4', 'Paquete de 500 hojas de papel bond', 30, 19.90, TRUE, 'Oficina'),
    ('Cuaderno A4 cuadriculado', 'Cuaderno de 100 hojas cuadriculadas', 18, 12.50, TRUE, 'Oficina'),
    ('Caja de lapiceros azules', 'Caja con 12 lapiceros de tinta azul', 10, 16.90, TRUE, 'Oficina'),
    ('Archivador de palanca', 'Archivador tamaño oficio con lomo ancho', 9, 14.90, TRUE, 'Oficina'),
    ('Grapadora metálica', 'Grapadora para escritorio con capacidad de 25 hojas', 5, 24.90, TRUE, 'Oficina'),
    ('Perforador de papel', 'Perforador metálico de dos orificios', 6, 22.50, TRUE, 'Oficina'),
    ('Notas adhesivas', 'Paquete de notas adhesivas de varios colores', 25, 8.90, TRUE, 'Oficina'),
    ('Marcadores resaltadores', 'Paquete con cuatro resaltadores', 12, 11.90, TRUE, 'Oficina'),
    ('Calculadora de escritorio', 'Calculadora de doce dígitos', 4, 34.90, TRUE, 'Oficina'),
    ('Sobres manila A4', 'Paquete con 25 sobres manila', 8, 17.90, TRUE, 'Oficina');

-- Diez productos de Limpieza.
INSERT INTO carga_productos
    (nombre, descripcion, stock, precio, estado, categoria_nombre)
VALUES
    ('Detergente en polvo 1 kg', 'Detergente para limpieza general', 16, 13.90, TRUE, 'Limpieza'),
    ('Lejía 1 litro', 'Lejía desinfectante para superficies', 14, 6.50, TRUE, 'Limpieza'),
    ('Limpiador multiuso', 'Limpiador líquido para diferentes superficies', 5, 11.90, TRUE, 'Limpieza'),
    ('Jabón líquido 500 ml', 'Jabón líquido antibacterial', 11, 9.90, TRUE, 'Limpieza'),
    ('Papel toalla', 'Paquete de dos rollos de papel absorbente', 20, 8.50, TRUE, 'Limpieza'),
    ('Bolsas para basura', 'Paquete de 20 bolsas grandes', 13, 12.90, TRUE, 'Limpieza'),
    ('Escoba de interiores', 'Escoba con cerdas suaves y mango plástico', 4, 18.90, TRUE, 'Limpieza'),
    ('Recogedor plástico', 'Recogedor con mango largo', 6, 14.90, TRUE, 'Limpieza'),
    ('Trapeador de microfibra', 'Trapeador absorbente con mango metálico', 3, 29.90, TRUE, 'Limpieza'),
    ('Desinfectante ambiental', 'Desinfectante en aerosol de 400 ml', 9, 15.90, TRUE, 'Limpieza');

-- Resuelve el ID de cada categoria por su nombre y evita duplicados.
INSERT INTO producto (
    nombre,
    descripcion,
    stock,
    precio,
    fecha_registro,
    estado,
    id_categoria
)
SELECT
    carga.nombre,
    carga.descripcion,
    carga.stock,
    carga.precio,
    CURDATE(),
    carga.estado,
    categoria.id_categoria
FROM carga_productos AS carga
INNER JOIN categoria
    ON categoria.nombre = carga.categoria_nombre
WHERE NOT EXISTS (
    SELECT 1
    FROM producto AS existente
    WHERE existente.nombre = carga.nombre
);

SET @productos_insertados = ROW_COUNT();

DROP TEMPORARY TABLE carga_productos;

COMMIT;

-- Resultados de comprobacion.
SELECT @productos_insertados AS productos_insertados;

SELECT
    categoria.id_categoria,
    categoria.nombre AS categoria,
    COUNT(producto.id_producto) AS cantidad_productos
FROM categoria
LEFT JOIN producto
    ON producto.id_categoria = categoria.id_categoria
GROUP BY
    categoria.id_categoria,
    categoria.nombre
ORDER BY categoria.nombre;

SELECT
    producto.id_producto,
    producto.nombre,
    categoria.nombre AS categoria,
    producto.stock,
    producto.precio,
    producto.fecha_registro,
    producto.estado
FROM producto
INNER JOIN categoria
    ON categoria.id_categoria = producto.id_categoria
ORDER BY
    categoria.nombre,
    producto.nombre;
