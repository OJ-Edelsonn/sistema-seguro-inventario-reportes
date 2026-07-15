package com.son.inventario.controller;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import com.son.inventario.entity.Categoria;
import com.son.inventario.entity.Producto;
import com.son.inventario.service.CategoriaService;
import com.son.inventario.service.ProductoService;

import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class ProductoControllerIntegrationTests {

    private final MockMvc mockMvc;
    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    @Autowired
    ProductoControllerIntegrationTests(
            MockMvc mockMvc,
            ProductoService productoService,
            CategoriaService categoriaService) {
        this.mockMvc = mockMvc;
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @Test
    void debeMostrarPaginaDeInicio() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void debeMostrarListadoDeProductos() throws Exception {
        mockMvc.perform(get("/productos"))
                .andExpect(status().isOk())
                .andExpect(view().name("productos/lista"))
                .andExpect(model().attribute("productos", notNullValue()))
                .andExpect(model().attribute("vistaStockBajo", false));
    }

    @Test
    void debeMostrarFormularioDeRegistro() throws Exception {
        mockMvc.perform(get("/productos/nuevo"))
                .andExpect(status().isOk())
                .andExpect(view().name("productos/formulario"))
                .andExpect(model().attribute("producto", notNullValue()))
                .andExpect(model().attribute("categorias", notNullValue()))
                .andExpect(model().attribute("modoEdicion", false));
    }

    @Test
    void debeMostrarProductosConStockBajo() throws Exception {
        mockMvc.perform(get("/productos/stock-bajo").param("stockMaximo", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("productos/lista"))
                .andExpect(model().attribute("productos", notNullValue()))
                .andExpect(model().attribute("vistaStockBajo", true))
                .andExpect(model().attribute("stockMaximo", 5));
    }

    @Test
    void debeRechazarProductoConDatosInvalidos() throws Exception {
        mockMvc.perform(post("/productos/guardar").with(csrf())
                        .param("nombre", "")
                        .param("stock", "-1")
                        .param("precio", "-0.01")
                        .param("categoria.idCategoria", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("productos/formulario"))
                .andExpect(model().attributeHasFieldErrors(
                        "producto", "nombre", "stock", "precio", "categoria"));
    }

    @Test
    @Transactional
    void debeMostrarDetalleYFormularioDeEdicion() throws Exception {
        Categoria categoria = categoriaService.listarTodas().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Se requiere una categoria de prueba"));
        Producto producto = productoService.guardar(new Producto(
                "Producto temporal MVC",
                "Se revierte al finalizar la prueba",
                4,
                new BigDecimal("25.90"),
                categoria));

        mockMvc.perform(get("/productos/detalle/{idProducto}", producto.getIdProducto()))
                .andExpect(status().isOk())
                .andExpect(view().name("productos/detalle"))
                .andExpect(model().attribute("producto", notNullValue()));

        mockMvc.perform(get("/productos/editar/{idProducto}", producto.getIdProducto()))
                .andExpect(status().isOk())
                .andExpect(view().name("productos/formulario"))
                .andExpect(model().attribute("producto", notNullValue()))
                .andExpect(model().attribute("categorias", notNullValue()))
                .andExpect(model().attribute("modoEdicion", true));
    }

    @Test
    void debeMostrarPagina404CuandoElProductoNoExiste() throws Exception {
        mockMvc.perform(get("/productos/detalle/{idProducto}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }
}
