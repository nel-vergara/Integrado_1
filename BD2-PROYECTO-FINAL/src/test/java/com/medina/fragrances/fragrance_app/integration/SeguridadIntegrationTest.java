package com.medina.fragrances.fragrance_app.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SeguridadIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void catalogoEsPublico() throws Exception {
        mvc.perform(get("/catalogo")).andExpect(status().isOk());
        mvc.perform(get("/catalogo-estatico")).andExpect(redirectedUrl("/catalogo"));
    }

    @Test
    void healthEsPublico() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void exportarExcelRequiereSesion() throws Exception {
        mvc.perform(get("/admin/productos/exportar")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void clienteNoAccedeAAdminNiAMetricas() throws Exception {
        mvc.perform(get("/admin/productos/exportar")).andExpect(status().isForbidden());
        mvc.perform(get("/actuator/metrics")).andExpect(status().isForbidden());
    }

    @Test
    void postSinTokenCsrfSeRechaza() throws Exception {
        mvc.perform(post("/contacto/enviar")).andExpect(status().isForbidden());
    }

    @Test
    void formularioInvalidoConTokenCsrfMuestraErrores() throws Exception {
        mvc.perform(post("/contacto/enviar").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().hasErrors());
    }
}
