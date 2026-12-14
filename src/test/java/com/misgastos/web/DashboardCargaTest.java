package com.misgastos.web;

/**
 * PRIORIDAD BAJA — TEST DE INTEGRACIÓN
 * Funcionalidad: Carga del dashboard sin errores
 *
 * Verifica que la pantalla principal carga correctamente con sesión activa,
 * con distintos estados de datos (sin movimientos, con movimientos,
 * con categorías con presupuesto) y que responde con vista HTML válida.
 */

import com.misgastos.BaseTest;
import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import com.misgastos.servicio.CategoriaService;
import com.misgastos.servicio.MovimientoService;
import com.misgastos.servicio.MovimientoForm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(
    prioridad     = "BAJA",
    tipo          = "TEST DE INTEGRACIÓN",
    funcionalidad = "Carga del dashboard sin errores"
)
class DashboardCargaTest extends BaseTest {

    @Autowired private CategoriaService categoriaService;
    @Autowired private MovimientoService movimientoService;

    @BeforeEach
    void limpiar() {
        movimientoRepository.deleteAll();
        categoriaRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /panel sin movimientos → HTTP 200 sin errores")
    void panel_sinMovimientos_devuelve200() throws Exception {
        mockMvc.perform(get("/panel").session(sessionAutenticada))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /panel → responde con tipo de contenido HTML")
    void panel_devuelveHTML() throws Exception {
        mockMvc.perform(get("/panel").session(sessionAutenticada))
               .andExpect(status().isOk())
               .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));
    }

    @Test
    @DisplayName("GET /panel con movimientos registrados → HTTP 200 sin errores")
    void panel_conMovimientos_devuelve200() throws Exception {
        var catId = categoriaService.crear("Alimentación", "GASTO").getId();
        var form  = new MovimientoForm();
        form.setTipo("GASTO"); form.setImporte("50,00");
        form.setFecha("2025-06-15"); form.setCategoriaId(catId);
        movimientoService.crear(form);

        mockMvc.perform(get("/panel").session(sessionAutenticada))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /panel → carga la vista 'panel' (no redirige ni devuelve error)")
    void panel_cargaVistaCorrecta() throws Exception {
        mockMvc.perform(get("/panel").session(sessionAutenticada))
               .andExpect(status().isOk())
               .andExpect(view().name("panel"));
    }

    @Test
    @DisplayName("GET /panel con categoría con presupuesto → HTTP 200 sin errores")
    void panel_conCategoriasConPresupuesto_devuelve200() throws Exception {
        var catId = categoriaService.crear("Ocio", "GASTO").getId();
        categoriaService.fijarPresupuesto(catId, "100,00");

        mockMvc.perform(get("/panel").session(sessionAutenticada))
               .andExpect(status().isOk());
    }
}
