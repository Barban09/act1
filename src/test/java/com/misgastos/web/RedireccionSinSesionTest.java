package com.misgastos.web;

/**
 * PRIORIDAD ALTA — TEST DE INTEGRACIÓN
 * Funcionalidad: Redirección al login sin sesión activa
 *
 * Verifica que todas las rutas protegidas redirigen a /login cuando no hay
 * sesión, y que responden con HTTP 200 cuando la sesión está activa.
 */

import com.misgastos.BaseTest;
import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(prioridad = "ALTA", tipo = "TEST DE INTEGRACIÓN", funcionalidad = "Redirección al login sin sesión activa")
class RedireccionSinSesionTest extends BaseTest {

    @Test @DisplayName("GET /panel sin sesión → redirige a /login")
    void panel_sinSesion_redirige() throws Exception {
        mockMvc.perform(get("/panel")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test @DisplayName("GET /movimientos sin sesión → redirige a /login")
    void movimientos_sinSesion_redirige() throws Exception {
        mockMvc.perform(get("/movimientos")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test @DisplayName("GET /nuevo-gasto sin sesión → redirige a /login")
    void nuevoGasto_sinSesion_redirige() throws Exception {
        mockMvc.perform(get("/nuevo-gasto")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test @DisplayName("GET /presupues sin sesión → redirige a /login")
    void presupuesto_sinSesion_redirige() throws Exception {
        mockMvc.perform(get("/presupues")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test @DisplayName("GET /transacciones sin sesión → redirige a /login")
    void transacciones_sinSesion_redirige() throws Exception {
        mockMvc.perform(get("/transacciones")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test @DisplayName("GET /panel con sesión activa → HTTP 200")
    void panel_conSesion_responde() throws Exception {
        mockMvc.perform(get("/panel").session(sessionAutenticada)).andExpect(status().isOk());
    }

    @Test @DisplayName("GET /movimientos con sesión activa → HTTP 200")
    void movimientos_conSesion_responde() throws Exception {
        mockMvc.perform(get("/movimientos").session(sessionAutenticada)).andExpect(status().isOk());
    }

    @Test @DisplayName("GET /nuevo-gasto con sesión activa → HTTP 200")
    void nuevoGasto_conSesion_responde() throws Exception {
        mockMvc.perform(get("/nuevo-gasto").session(sessionAutenticada)).andExpect(status().isOk());
    }

    @Test @DisplayName("GET /presupues con sesión activa → HTTP 200")
    void presupuesto_conSesion_responde() throws Exception {
        mockMvc.perform(get("/presupues").session(sessionAutenticada)).andExpect(status().isOk());
    }

    @Test @DisplayName("GET /transacciones con sesión activa → HTTP 200")
    void transacciones_conSesion_responde() throws Exception {
        mockMvc.perform(get("/transacciones").session(sessionAutenticada)).andExpect(status().isOk());
    }
}
