package com.misgastos.web;

/**
 * PRIORIDAD BAJA — TEST DE INTEGRACIÓN
 * Funcionalidad: Página 404 personalizada
 *
 * Verifica que al acceder a una URL inexistente la aplicación devuelve
 * HTTP 404, no muestra la página de error genérica de Spring
 * y no expone ningún stack trace en la respuesta.
 */

import com.misgastos.BaseTest;
import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(
    prioridad     = "BAJA",
    tipo          = "TEST DE INTEGRACIÓN",
    funcionalidad = "Página 404 personalizada"
)
class Pagina404Test extends BaseTest {

    @Test
    @DisplayName("GET /ruta-inexistente → devuelve HTTP 404 (no 200 ni 500)")
    void rutaInexistente_devuelve404() throws Exception {
        mockMvc.perform(get("/ruta-que-no-existe"))
               .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /ruta-inexistente → no muestra Whitelabel Error Page de Spring")
    void rutaInexistente_noMuestraWhitelabel() throws Exception {
        var body = mockMvc.perform(get("/ruta-que-no-existe"))
               .andReturn()
               .getResponse()
               .getContentAsString();

        assertFalse(body.contains("Whitelabel Error Page"),
               "No debe mostrar la página de error por defecto de Spring");
    }

    @Test
    @DisplayName("GET /ruta-inexistente → no devuelve stack trace ni mensaje de excepción")
    void rutaInexistente_noDevuelveStackTrace() throws Exception {
        var body = mockMvc.perform(get("/ruta-que-no-existe"))
               .andReturn()
               .getResponse()
               .getContentAsString();

        assertFalse(body.contains("java.lang") || body.contains("Exception") || body.contains("at com."),
               "No debe exponer un stack trace en la respuesta");
    }
}
