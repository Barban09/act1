package com.misgastos.web;

/**
 * PRIORIDAD BAJA — TEST DE INTEGRACIÓN
 * Funcionalidad: Vista /presupues sin categorías con presupuesto
 *
 * Verifica que la pantalla de presupuestos carga sin errores en todos los
 * escenarios posibles: sin categorías, con categorías sin presupuesto,
 * con presupuesto asignado, y con categorías de tipo ingreso.
 */

import com.misgastos.BaseTest;
import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import com.misgastos.servicio.CategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(
    prioridad     = "BAJA",
    tipo          = "TEST DE INTEGRACIÓN",
    funcionalidad = "Vista /presupues sin categorías con presupuesto"
)
class PresupuestoVistaTest extends BaseTest {

    @Autowired private CategoriaService categoriaService;

    @BeforeEach
    void limpiar() {
        movimientoRepository.deleteAll();
        categoriaRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /presupues sin ninguna categoría → HTTP 200 sin errores")
    void presupues_sinCategorias_devuelve200() throws Exception {
        mockMvc.perform(get("/presupues").session(sessionAutenticada))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /presupues con categorías de gasto sin presupuesto → HTTP 200")
    void presupues_categoriasSinPresupuesto_devuelve200() throws Exception {
        categoriaService.crear("Alimentación", "GASTO");
        categoriaService.crear("Transporte",   "GASTO");

        mockMvc.perform(get("/presupues").session(sessionAutenticada))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /presupues con categoría GASTO con presupuesto → HTTP 200 y vista 'presupuesto'")
    void presupues_categoriaConPresupuesto_cargaVista() throws Exception {
        var catId = categoriaService.crear("Ocio", "GASTO").getId();
        categoriaService.fijarPresupuesto(catId, "150,00");

        mockMvc.perform(get("/presupues").session(sessionAutenticada))
               .andExpect(status().isOk())
               .andExpect(view().name("presupues"));
    }

    @Test
    @DisplayName("GET /presupues con solo categoría de tipo INGRESO → HTTP 200 (ingresos no tienen presupuesto)")
    void presupues_soloCategoriasIngreso_devuelve200() throws Exception {
        categoriaService.crear("Nómina", "INGRESO");

        mockMvc.perform(get("/presupues").session(sessionAutenticada))
               .andExpect(status().isOk());
    }
}
