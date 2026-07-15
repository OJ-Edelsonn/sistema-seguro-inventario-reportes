package com.son.inventario.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.son.inventario.entity.Categoria;
import com.son.inventario.entity.Producto;
import com.son.inventario.service.CategoriaService;
import com.son.inventario.service.ProductoService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    private static final int LIMITE_STOCK_PREDETERMINADO = 5;

    private final ProductoService productoService;
    private final CategoriaService categoriaService;

    public ProductoController(ProductoService productoService, CategoriaService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(@RequestParam(name = "nombre", required = false) String nombre, Model model) {
        model.addAttribute("productos", productoService.buscarPorNombre(nombre));
        model.addAttribute("nombreBusqueda", nombre == null ? "" : nombre.trim());
        model.addAttribute("tituloListado", "Productos registrados");
        model.addAttribute("vistaStockBajo", false);
        model.addAttribute("stockMaximo", LIMITE_STOCK_PREDETERMINADO);
        return "productos/lista";
    }

    @GetMapping("/stock-bajo")
    public String listarStockBajo(
            @RequestParam(name = "stockMaximo", defaultValue = "5") Integer stockMaximo,
            Model model) {
        List<Producto> productos;

        try {
            productos = productoService.listarConStockBajo(stockMaximo);
        } catch (IllegalArgumentException exception) {
            productos = List.of();
            model.addAttribute("mensajeError", exception.getMessage());
        }

        model.addAttribute("productos", productos);
        model.addAttribute("nombreBusqueda", "");
        model.addAttribute("tituloListado", "Productos con stock bajo");
        model.addAttribute("vistaStockBajo", true);
        model.addAttribute("stockMaximo", stockMaximo);
        return "productos/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioRegistro(Model model) {
        Producto producto = new Producto();
        producto.setCategoria(new Categoria());

        model.addAttribute("producto", producto);
        prepararFormulario(model, false);
        return "productos/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @Valid @ModelAttribute("producto") Producto producto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        validarCategoriaSeleccionada(producto, bindingResult);

        if (bindingResult.hasErrors()) {
            prepararFormulario(model, false);
            return "productos/formulario";
        }

        try {
            productoService.guardar(producto);
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("producto.invalido", exception.getMessage());
            prepararFormulario(model, false);
            return "productos/formulario";
        }

        redirectAttributes.addFlashAttribute("mensajeExito", "Producto registrado correctamente.");
        return "redirect:/productos";
    }

    @GetMapping("/detalle/{idProducto}")
    public String mostrarDetalle(@PathVariable Long idProducto, Model model) {
        model.addAttribute("producto", productoService.buscarPorId(idProducto));
        return "productos/detalle";
    }

    @GetMapping("/editar/{idProducto}")
    public String mostrarFormularioEdicion(
            @PathVariable Long idProducto,
            Model model) {
        model.addAttribute("producto", productoService.buscarPorId(idProducto));
        prepararFormulario(model, true);
        return "productos/formulario";
    }

    @PostMapping("/actualizar/{idProducto}")
    public String actualizar(
            @PathVariable Long idProducto,
            @Valid @ModelAttribute("producto") Producto producto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        producto.setIdProducto(idProducto);
        validarCategoriaSeleccionada(producto, bindingResult);

        if (bindingResult.hasErrors()) {
            prepararFormulario(model, true);
            return "productos/formulario";
        }

        try {
            productoService.actualizar(idProducto, producto);
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("producto.invalido", exception.getMessage());
            prepararFormulario(model, true);
            return "productos/formulario";
        }

        redirectAttributes.addFlashAttribute("mensajeExito", "Producto actualizado correctamente.");
        return "redirect:/productos";
    }

    @PostMapping("/eliminar/{idProducto}")
    public String eliminar(@PathVariable Long idProducto, RedirectAttributes redirectAttributes) {
        productoService.eliminar(idProducto);
        redirectAttributes.addFlashAttribute("mensajeExito", "Producto eliminado correctamente.");

        return "redirect:/productos";
    }

    private void prepararFormulario(Model model, boolean modoEdicion) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("modoEdicion", modoEdicion);
        model.addAttribute("tituloFormulario", modoEdicion ? "Editar producto" : "Registrar producto");
    }

    private void validarCategoriaSeleccionada(Producto producto, BindingResult bindingResult) {
        if (producto.getCategoria() == null) {
            if (!bindingResult.hasFieldErrors("categoria")) {
                bindingResult.rejectValue("categoria", "producto.categoria", "Debe seleccionar una categoria");
            }
            producto.setCategoria(new Categoria());
            return;
        }

        if (producto.getCategoria().getIdCategoria() == null && !bindingResult.hasFieldErrors("categoria")) {
            bindingResult.rejectValue("categoria", "producto.categoria", "Debe seleccionar una categoria");
        }
    }
}
