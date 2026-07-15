package com.son.inventario.service;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.son.inventario.entity.Categoria;
import com.son.inventario.entity.Producto;
import com.son.inventario.exception.ProductoNoEncontradoException;

import jakarta.transaction.Transactional;

@SpringBootTest
class ProductoServiceIntegrationTests {

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    @Autowired
    ProductoServiceIntegrationTests(ProductoService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @Test
    void ejecutaLasConsultasDeLosServicios() {
        assertThat(categoriaService.listarTodas()).isNotNull();
        assertThat(productoService.listarTodos()).isNotNull();
        assertThat(productoService.buscarPorNombre("producto-que-no-existe")).isNotNull();
        assertThat(productoService.listarConStockBajo(10)).isNotNull();
    }

    @Test
    void lanzaExcepcionCuandoElProductoNoExiste() {
        assertThatThrownBy(() -> productoService.buscarPorId(Long.MAX_VALUE))
                .isInstanceOf(ProductoNoEncontradoException.class)
                .hasMessageContaining("No se encontro el producto");
    }

    @Test
    void rechazaUnLimiteDeStockNegativo() {
        assertThatThrownBy(() -> productoService.listarConStockBajo(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mayor o igual a cero");
    }

    @Test
    @Transactional
    void ejecutaCicloCompletoDeGuardarActualizarYEliminar() {
        Categoria categoria = categoriaService.listarTodas().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Se requiere una categoria de prueba"));

        Producto nuevo = new Producto(
                "Producto temporal CRUD",
                "Creado dentro de una transaccion de prueba",
                8,
                new BigDecimal("19.90"),
                categoria);

        Producto guardado = productoService.guardar(nuevo);
        assertThat(guardado.getIdProducto()).isNotNull();

        Producto cambios = new Producto(
                "Producto temporal actualizado",
                "Actualizado correctamente",
                12,
                new BigDecimal("24.50"),
                categoria);
        cambios.setEstado(Boolean.FALSE);

        Producto actualizado = productoService.actualizar(guardado.getIdProducto(), cambios);
        assertThat(actualizado.getNombre()).isEqualTo("Producto temporal actualizado");
        assertThat(actualizado.getStock()).isEqualTo(12);
        assertThat(actualizado.getEstado()).isFalse();

        productoService.eliminar(guardado.getIdProducto());
        assertThatThrownBy(() -> productoService.buscarPorId(guardado.getIdProducto()))
                .isInstanceOf(ProductoNoEncontradoException.class);
    }
}
