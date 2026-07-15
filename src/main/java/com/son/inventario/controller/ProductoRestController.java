package com.son.inventario.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.son.inventario.entity.Producto;
import com.son.inventario.service.ProductoService;

@RestController
@RequestMapping("/api/productos")
public class ProductoRestController {

    private final ProductoService productoService;

    public ProductoRestController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public ResponseEntity<List<Producto>> listar(
            @RequestParam(name = "nombre", required = false) String nombre) {
        return ResponseEntity.ok(productoService.buscarPorNombre(nombre));
    }

    @GetMapping("/{idProducto}")
    public ResponseEntity<Producto> buscarPorId(@PathVariable Long idProducto) {
        return ResponseEntity.ok(productoService.buscarPorId(idProducto));
    }

    @GetMapping("/procedimiento")
    public ResponseEntity<List<Producto>> listarMedianteProcedimiento() {
        return ResponseEntity.ok(productoService.listarMedianteProcedimiento());
    }
}
