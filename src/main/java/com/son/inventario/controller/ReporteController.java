package com.son.inventario.controller;

import java.nio.charset.StandardCharsets;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.son.inventario.service.ProductoService;
import com.son.inventario.service.ReporteService;

@Controller
@RequestMapping("/reportes/productos")
public class ReporteController {

    private static final MediaType TIPO_CSV = MediaType.parseMediaType("text/csv;charset=UTF-8");
    private static final MediaType TIPO_EXCEL = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    private static final MediaType TIPO_XML = MediaType.APPLICATION_XML;

    private final ProductoService productoService;
    private final ReporteService reporteService;

    public ReporteController(ProductoService productoService, ReporteService reporteService) {
        this.productoService = productoService;
        this.reporteService = reporteService;
    }

    @GetMapping("/csv")
    public ResponseEntity<byte[]> descargarCsv() {
        return construirDescarga(
                reporteService.generarCsv(productoService.listarTodos()),
                TIPO_CSV,
                "productos.csv");
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> descargarExcel() {
        return construirDescarga(
                reporteService.generarExcel(productoService.listarTodos()),
                TIPO_EXCEL,
                "productos.xlsx");
    }

    @GetMapping("/xml")
    public ResponseEntity<byte[]> descargarXml() {
        return construirDescarga(
                reporteService.generarXml(productoService.listarTodos()),
                TIPO_XML,
                "productos.xml");
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> mostrarPdf() {
        byte[] contenido = reporteService.generarPdf(productoService.listarTodos());
        HttpHeaders encabezados = new HttpHeaders();
        encabezados.setContentType(MediaType.APPLICATION_PDF);
        encabezados.setContentDisposition(ContentDisposition.inline()
                .filename("productos.pdf", StandardCharsets.UTF_8)
                .build());
        encabezados.setContentLength(contenido.length);
        return ResponseEntity.ok().headers(encabezados).body(contenido);
    }

    private ResponseEntity<byte[]> construirDescarga(byte[] contenido, MediaType tipo, String nombreArchivo) {
        HttpHeaders encabezados = new HttpHeaders();
        encabezados.setContentType(tipo);
        encabezados.setContentDisposition(ContentDisposition.attachment()
                .filename(nombreArchivo, StandardCharsets.UTF_8)
                .build());
        encabezados.setContentLength(contenido.length);
        return ResponseEntity.ok().headers(encabezados).body(contenido);
    }
}
