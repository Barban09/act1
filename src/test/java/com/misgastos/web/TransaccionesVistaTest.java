package com.misgastos.web;

/**
 * PRIORIDAD BAJA — TEST DE INTEGRACIÓN
 * Funcionalidad: Vista /transacciones sin filtros aplicados
 *
 * Verifica que la pantalla de transacciones responde con HTTP 200
 * en todos los casos: sin movimientos, con movimientos, y aplicando
 * filtros de mes o tipo.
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(
    prioridad     = "BAJA",
    tipo          = "TEST DE INTEGRACIÓN",
    funcionalidad = "Vista /transacciones sin filtros aplicados"
)
class TransaccionesVistaTest extends BaseTest {

    @Autowired private CategoriaService categoriaService;
    @Autowired private MovimientoService movimientoService;
    private Long gastoId;

    @BeforeEach
    void setup() {
        movimientoRepository.deleteAll();
        categoriaRepository.deleteAll();
        gastoId = categoriaService.crear("Alimentación", "GASTO").getId();
    }

    private MovimientoForm form(String tipo, String importe, String fecha, Long catId) {
        MovimientoForm f = new MovimientoForm();
        f.setTipo(tipo); f.setImporte(importe);
        f.setFecha(fecha); f.setCategoriaId(catId);
        return f;
    }

    @Test
    @DisplayName("GET /transacciones sin movimientos → HTTP 200 con lista vacía")
    void transacciones_sinMovimientos_devuelve200() throws Exception {
        mockMvc.perform(get("/transacciones").session(sessionAutenticada))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /transacciones con movimientos → HTTP 200 con lista completa")
    void transacciones_conMovimientos_devuelve200() throws Exception {
        movimientoService.crear(form("GASTO", "30,00", "2025-06-10", gastoId));
        movimientoService.crear(form("GASTO", "15,00", "2025-06-20", gastoId));

        mockMvc.perform(get("/transacciones").session(sessionAutenticada))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /transacciones?mes=2025-06 → HTTP 200 filtrando por mes")
    void transacciones_filtroMes_devuelve200() throws Exception {
        movimientoService.crear(form("GASTO", "50,00", "2025-06-01", gastoId));

        mockMvc.perform(get("/transacciones").param("mes", "2025-06")
               .session(sessionAutenticada))
               .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /transacciones?tipo=GASTO → HTTP 200 filtrando por tipo")
    void transacciones_filtroTipo_devuelve200() throws Exception {
        movimientoService.crear(form("GASTO", "25,00", "2025-06-15", gastoId));

        mockMvc.perform(get("/transacciones").param("tipo", "GASTO")
               .session(sessionAutenticada))
               .andExpect(status().isOk());
    }
}
