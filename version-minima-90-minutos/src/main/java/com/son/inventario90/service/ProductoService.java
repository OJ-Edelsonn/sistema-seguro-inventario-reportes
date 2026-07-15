package com.son.inventario90.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.son.inventario90.entity.Producto;
import com.son.inventario90.exception.ProductoNoEncontradoException;
import com.son.inventario90.repository.ProductoRepository;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> listar(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return productoRepository.findAll();
        }
        return productoRepository.findByNombreContainingIgnoreCase(nombre.trim());
    }

    public Producto buscarPorId(Long idProducto) {
        return productoRepository.findById(idProducto)
                .orElseThrow(() -> new ProductoNoEncontradoException(idProducto));
    }
}
