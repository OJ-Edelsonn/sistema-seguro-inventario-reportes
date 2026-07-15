package com.son.inventario.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SeguridadIntegrationTests {

    private final MockMvc mockMvc;

    @Autowired
    SeguridadIntegrationTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void debeSolicitarAutenticacionParaLaPaginaPrincipal() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void debePermitirAccesoPublicoAlLogin() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void debeAutenticarCredencialesAcademicasConBcrypt() throws Exception {
        mockMvc.perform(formLogin().user("admin").password("Admin123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(authenticated().withUsername("admin"));

        mockMvc.perform(formLogin().user("admin").password("incorrecta"))
                .andExpect(status().is3xxRedirection())
                .andExpect(unauthenticated());
    }

    @Test
    @WithMockUser(username = "consulta", roles = "USER")
    void usuarioConsultaPuedeListarPeroNoRegistrar() throws Exception {
        mockMvc.perform(get("/productos"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/productos/nuevo"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/acceso-denegado"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void administradorPuedeAbrirElFormulario() throws Exception {
        mockMvc.perform(get("/productos/nuevo"))
                .andExpect(status().isOk())
                .andExpect(view().name("productos/formulario"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void debeBloquearPostSinTokenCsrf() throws Exception {
        mockMvc.perform(post("/productos/guardar"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void debeCerrarSesionConPostYCsrf() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }
}
