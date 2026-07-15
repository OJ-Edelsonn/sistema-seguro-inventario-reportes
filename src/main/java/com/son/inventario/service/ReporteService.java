package com.son.inventario.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.dataformat.xml.JacksonXmlModule;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.son.inventario.entity.Producto;
import com.son.inventario.interoperabilidad.ProductosXml;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
public class ReporteService {

    private static final String[] ENCABEZADOS = {
            "ID", "Nombre", "Descripcion", "Categoria", "Stock", "Precio", "Estado", "Fecha de registro"
    };

    public byte[] generarCsv(List<Producto> productos) {
        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append(String.join(",", ENCABEZADOS)).append("\r\n");

        for (Producto producto : productos) {
            csv.append(escaparCsv(producto.getIdProducto())).append(',')
                    .append(escaparCsv(producto.getNombre())).append(',')
                    .append(escaparCsv(producto.getDescripcion())).append(',')
                    .append(escaparCsv(producto.getCategoria().getNombre())).append(',')
                    .append(escaparCsv(producto.getStock())).append(',')
                    .append(escaparCsv(producto.getPrecio())).append(',')
                    .append(escaparCsv(Boolean.TRUE.equals(producto.getEstado()) ? "Activo" : "Inactivo")).append(',')
                    .append(escaparCsv(producto.getFechaRegistro()))
                    .append("\r\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] generarExcel(List<Producto> productos) {
        try (Workbook libro = new XSSFWorkbook();
                ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Sheet hoja = libro.createSheet("Productos");
            CellStyle estiloEncabezado = crearEstiloEncabezado(libro);
            CellStyle estiloPrecio = crearEstiloPrecio(libro);

            Row encabezado = hoja.createRow(0);
            for (int columna = 0; columna < ENCABEZADOS.length; columna++) {
                Cell celda = encabezado.createCell(columna);
                celda.setCellValue(ENCABEZADOS[columna]);
                celda.setCellStyle(estiloEncabezado);
            }

            int numeroFila = 1;
            for (Producto producto : productos) {
                Row fila = hoja.createRow(numeroFila++);
                fila.createCell(0).setCellValue(producto.getIdProducto());
                fila.createCell(1).setCellValue(producto.getNombre());
                fila.createCell(2).setCellValue(valorSeguro(producto.getDescripcion()));
                fila.createCell(3).setCellValue(producto.getCategoria().getNombre());
                fila.createCell(4).setCellValue(producto.getStock());

                Cell precio = fila.createCell(5);
                precio.setCellValue(producto.getPrecio().doubleValue());
                precio.setCellStyle(estiloPrecio);

                fila.createCell(6).setCellValue(Boolean.TRUE.equals(producto.getEstado()) ? "Activo" : "Inactivo");
                fila.createCell(7).setCellValue(producto.getFechaRegistro().toString());
            }

            hoja.createFreezePane(0, 1);
            for (int columna = 0; columna < ENCABEZADOS.length; columna++) {
                hoja.autoSizeColumn(columna);
                hoja.setColumnWidth(columna, Math.min(hoja.getColumnWidth(columna) + 800, 15000));
            }

            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo generar el archivo Excel", exception);
        }
    }

    public byte[] generarXml(List<Producto> productos) {
        JacksonXmlModule moduloXml = new JacksonXmlModule();
        moduloXml.setDefaultUseWrapper(false);

        XmlMapper xmlMapper = new XmlMapper(moduloXml);
        xmlMapper.registerModule(new JavaTimeModule());
        xmlMapper.enable(SerializationFeature.INDENT_OUTPUT);

        try {
            return xmlMapper.writeValueAsBytes(new ProductosXml(productos));
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo generar el archivo XML", exception);
        }
    }

    public byte[] generarPdf(List<Producto> productos) {
        ClassPathResource plantilla = new ClassPathResource("reportes/productos.jrxml");
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("FECHA_GENERACION", LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));

        try (InputStream entrada = plantilla.getInputStream()) {
            JasperReport reporte = JasperCompileManager.compileReport(entrada);
            JasperPrint impresion = JasperFillManager.fillReport(
                    reporte,
                    parametros,
                    new JRBeanCollectionDataSource(productos));
            return JasperExportManager.exportReportToPdf(impresion);
        } catch (IOException | JRException exception) {
            throw new IllegalStateException("No se pudo generar el reporte PDF", exception);
        }
    }

    private String escaparCsv(Object valor) {
        String texto = valor == null ? "" : String.valueOf(valor);
        return '"' + texto.replace("\"", "\"\"") + '"';
    }

    private CellStyle crearEstiloEncabezado(Workbook libro) {
        Font fuente = libro.createFont();
        fuente.setBold(true);
        fuente.setColor(IndexedColors.WHITE.getIndex());

        CellStyle estilo = libro.createCellStyle();
        estilo.setFont(fuente);
        estilo.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estilo;
    }

    private CellStyle crearEstiloPrecio(Workbook libro) {
        CellStyle estilo = libro.createCellStyle();
        estilo.setDataFormat(libro.createDataFormat().getFormat("S/ #,##0.00"));
        return estilo;
    }

    private String valorSeguro(String valor) {
        return valor == null ? "" : valor;
    }
}
