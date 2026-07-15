package com.son.inventario90.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.son.inventario90.entity.Producto;
import com.son.inventario90.service.ProductoService;

@Controller
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping({"/", "/productos"})
    public String listar(@RequestParam(required = false) String nombre, Model model) {
        model.addAttribute("productos", productoService.listar(nombre));
        model.addAttribute("nombre", nombre == null ? "" : nombre);
        return "productos";
    }

    @GetMapping("/api/productos")
    @ResponseBody
    public List<Producto> listarJson() {
        return productoService.listar(null);
    }

    @GetMapping("/api/productos/{idProducto}")
    @ResponseBody
    public Producto buscarJson(@PathVariable Long idProducto) {
        return productoService.buscarPorId(idProducto);
    }

    @GetMapping("/reportes/productos.csv")
    public ResponseEntity<byte[]> descargarCsv() {
        StringBuilder csv = new StringBuilder("ID,Nombre,Categoria,Stock\r\n");
        for (Producto producto : productoService.listar(null)) {
            csv.append(producto.getIdProducto()).append(',')
                    .append(escapar(producto.getNombre())).append(',')
                    .append(escapar(producto.getCategoria().getNombre())).append(',')
                    .append(producto.getStock()).append("\r\n");
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=productos.csv")
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String escapar(String texto) {
        return '"' + texto.replace("\"", "\"\"") + '"';
    }
}
