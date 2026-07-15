package com.son.inventario.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "consulta", roles = "USER")
class ReporteControllerIntegrationTests {

    private final MockMvc mockMvc;

    @Autowired
    ReporteControllerIntegrationTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void debeDescargarCsv() throws Exception {
        byte[] contenido = mockMvc.perform(get("/reportes/productos/csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("attachment")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(new String(contenido, StandardCharsets.UTF_8)).contains("ID,Nombre");
    }

    @Test
    void debeDescargarExcelXlsx() throws Exception {
        byte[] contenido = mockMvc.perform(get("/reportes/productos/excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("productos.xlsx")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(contenido).startsWith((byte) 'P', (byte) 'K');
    }

    @Test
    void debeDescargarXml() throws Exception {
        byte[] contenido = mockMvc.perform(get("/reportes/productos/xml"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("productos.xml")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(new String(contenido, StandardCharsets.UTF_8)).contains("<productos");
    }

    @Test
    void debeGenerarPdfConJasperReports() throws Exception {
        byte[] contenido = mockMvc.perform(get("/reportes/productos/pdf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("inline")))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(contenido).startsWith((byte) '%', (byte) 'P', (byte) 'D', (byte) 'F');
    }
}
