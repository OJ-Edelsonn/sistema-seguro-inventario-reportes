package com.son.inventario.exception;

public class ProductoNoEncontradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ProductoNoEncontradoException(Long idProducto) {
        super(idProducto == null
                ? "El ID del producto es obligatorio"
                : "No se encontro el producto con ID: " + idProducto);
    }
}
