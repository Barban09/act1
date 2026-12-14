package com.misgastos.servicio;

/**
 * PRIORIDAD ALTA — TEST UNITARIO
 * Funcionalidad: Estado del presupuesto
 *
 * Verifica que el cálculo del estado (OK, AVISO, EXCEDIDO, SIN_PRESUPUESTO)
 * es correcto en todos los umbrales: sin presupuesto, por debajo del 80%,
 * entre 80-100% y por encima del 100%.
 */

import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import com.misgastos.servicio.ResumenService.Estado;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(prioridad = "ALTA", tipo = "TEST UNITARIO", funcionalidad = "Estado del presupuesto")
class ResumenServiceTest {

    @Test @DisplayName("Gastado=0, Presupuesto=null → SIN_PRESUPUESTO")
    void estado_sinPresupuesto_devuelveSinPresupuesto() {
        assertEquals(Estado.SIN_PRESUPUESTO, ResumenService.estado(0L, null));
    }

    @Test @DisplayName("Gastado=0, Presupuesto=0 → SIN_PRESUPUESTO")
    void estado_presupuestoCero_devuelveSinPresupuesto() {
        assertEquals(Estado.SIN_PRESUPUESTO, ResumenService.estado(0L, 0L));
    }

    @Test @DisplayName("Gastado=5000, Presupuesto=null → SIN_PRESUPUESTO")
    void estado_gastoConPresupuestoNulo_devuelveSinPresupuesto() {
        assertEquals(Estado.SIN_PRESUPUESTO, ResumenService.estado(5000L, null));
    }

    @Test @DisplayName("Gastado=0 (0%), Presupuesto=10000 → OK")
    void estado_gastosCero_devuelveOk() {
        assertEquals(Estado.OK, ResumenService.estado(0L, 10000L));
    }

    @Test @DisplayName("Gastado=7900 (79%), Presupuesto=10000 → OK")
    void estado_gastosPorDebajo80_devuelveOk() {
        assertEquals(Estado.OK, ResumenService.estado(7900L, 10000L));
    }

    @Test @DisplayName("Gastado=7999 (79,9%), Presupuesto=10000 → OK")
    void estado_gastosJustoBajo80_devuelveOk() {
        assertEquals(Estado.OK, ResumenService.estado(7999L, 10000L));
    }

    @Test @DisplayName("Gastado=8000 (80%), Presupuesto=10000 → AVISO")
    void estado_gastosJusto80_devuelveAviso() {
        assertEquals(Estado.AVISO, ResumenService.estado(8000L, 10000L));
    }

    @Test @DisplayName("Gastado=9000 (90%), Presupuesto=10000 → AVISO")
    void estado_gastosPorEncima80_devuelveAviso() {
        assertEquals(Estado.AVISO, ResumenService.estado(9000L, 10000L));
    }

    @Test @DisplayName("Gastado=9999 (99,9%), Presupuesto=10000 → AVISO")
    void estado_gastosJustoAntesDeLimite_devuelveAviso() {
        assertEquals(Estado.AVISO, ResumenService.estado(9999L, 10000L));
    }

    @Test @DisplayName("Gastado=10000 (100%), Presupuesto=10000 → AVISO (no excedido)")
    void estado_gastosIgualesAlPresupuesto_devuelveExcedido() {
        assertEquals(Estado.AVISO, ResumenService.estado(10000L, 10000L));
    }

    @Test @DisplayName("Gastado=11000 (110%), Presupuesto=10000 → EXCEDIDO")
    void estado_gastosSupenanPresupuesto_devuelveExcedido() {
        assertEquals(Estado.EXCEDIDO, ResumenService.estado(11000L, 10000L));
    }

    @Test @DisplayName("Gastado=50000 (500%), Presupuesto=10000 → EXCEDIDO")
    void estado_gastosMuySuperiores_devuelveExcedido() {
        assertEquals(Estado.EXCEDIDO, ResumenService.estado(50000L, 10000L));
    }
}
