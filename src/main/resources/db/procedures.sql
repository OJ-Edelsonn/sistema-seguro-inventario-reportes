DROP PROCEDURE IF EXISTS SP_LISTAR_PRODUCTOS;

CREATE PROCEDURE SP_LISTAR_PRODUCTOS()
SELECT id_producto, nombre, descripcion, stock, precio, fecha_registro, estado, id_categoria
FROM producto
ORDER BY nombre;
