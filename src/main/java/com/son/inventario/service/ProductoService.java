package com.son.inventario.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.son.inventario.entity.Categoria;
import com.son.inventario.entity.Producto;
import com.son.inventario.exception.ProductoNoEncontradoException;
import com.son.inventario.repository.ProductoRepository;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public Producto buscarPorId(Long idProducto) {
        if (idProducto == null) {
            throw new ProductoNoEncontradoException(null);
        }

        return productoRepository.findById(idProducto)
                .orElseThrow(() -> new ProductoNoEncontradoException(idProducto));
    }

    public List<Producto> buscarPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return listarTodos();
        }

        return productoRepository.findByNombreContainingIgnoreCase(nombre.trim());
    }

    public List<Producto> listarConStockBajo(Integer stockMaximo) {
        if (stockMaximo == null || stockMaximo < 0) {
            throw new IllegalArgumentException("El limite de stock debe ser mayor o igual a cero");
        }

        return productoRepository.findByStockLessThanEqual(stockMaximo);
    }

    public List<Producto> listarMedianteProcedimiento() {
        return productoRepository.listarMedianteProcedimiento();
    }

    @Transactional
    public Producto guardar(Producto producto) {
        validarProductoNoNulo(producto);

        producto.setCategoria(obtenerCategoriaExistente(producto));

        if (producto.getFechaRegistro() == null) {
            producto.setFechaRegistro(LocalDate.now());
        }

        if (producto.getEstado() == null) {
            producto.setEstado(Boolean.TRUE);
        }

        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(Long idProducto, Producto productoActualizado) {
        validarProductoNoNulo(productoActualizado);

        Producto productoExistente = buscarPorId(idProducto);
        Categoria categoriaExistente = obtenerCategoriaExistente(productoActualizado);

        productoExistente.setNombre(productoActualizado.getNombre());
        productoExistente.setDescripcion(productoActualizado.getDescripcion());
        productoExistente.setStock(productoActualizado.getStock());
        productoExistente.setPrecio(productoActualizado.getPrecio());
        productoExistente.setCategoria(categoriaExistente);

        if (productoActualizado.getEstado() != null) {
            productoExistente.setEstado(productoActualizado.getEstado());
        }

        return productoRepository.save(productoExistente);
    }

    @Transactional
    public void eliminar(Long idProducto) {
        Producto producto = buscarPorId(idProducto);
        productoRepository.delete(producto);
    }

    private Categoria obtenerCategoriaExistente(Producto producto) {
        if (producto.getCategoria() == null || producto.getCategoria().getIdCategoria() == null) {
            throw new IllegalArgumentException("Debe seleccionar una categoria valida");
        }

        return categoriaService.buscarPorId(producto.getCategoria().getIdCategoria());
    }

    private void validarProductoNoNulo(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
    }
}
