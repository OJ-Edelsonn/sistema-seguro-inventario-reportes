package com.son.inventario.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "consulta", roles = "USER")
class ProductoRestControllerIntegrationTests {

    private final MockMvc mockMvc;

    @Autowired
    ProductoRestControllerIntegrationTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void debeListarProductosEnJson() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(result -> MediaType.APPLICATION_JSON.isCompatibleWith(
                        MediaType.parseMediaType(result.getResponse().getContentType())))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void debeResponderJson404CuandoElProductoNoExiste() throws Exception {
        mockMvc.perform(get("/api/productos/{idProducto}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estado").value(404))
                .andExpect(jsonPath("$.mensaje").value(
                        "No se encontro el producto con ID: " + Long.MAX_VALUE));
    }

    @Test
    void debeListarProductosMedianteProcedimientoAlmacenado() throws Exception {
        mockMvc.perform(get("/api/productos/procedimiento"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
