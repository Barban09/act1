package com.misgastos.servicio;

/**
 * PRIORIDAD MEDIA — TEST DE INTEGRACIÓN
 * Funcionalidad: Fijación de presupuesto a categoría
 *
 * Verifica que se puede asignar un presupuesto mensual a una categoría de gasto,
 * que se elimina al pasar "0" o vacío, y que las categorías de ingreso
 * no admiten presupuesto.
 */

import com.misgastos.BaseTest;
import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(prioridad = "MEDIA", tipo = "TEST DE INTEGRACIÓN", funcionalidad = "Fijación de presupuesto a categoría")
class PresupuestoCategoriaTest extends BaseTest {

    @Autowired private CategoriaService categoriaService;
    private Long gastoId;
    private Long ingresoId;

    @BeforeEach
    void setup() {
        movimientoRepository.deleteAll();
        categoriaRepository.deleteAll();
        gastoId = categoriaService.crear("Alimentación", "GASTO").getId();
        ingresoId = categoriaService.crear("Nómina", "INGRESO").getId();
    }

    @Test @DisplayName("Fijar \"200,00\" a categoría GASTO → guardado como 20000 céntimos")
    void fijarPresupuesto_seGuardaCorrectamente() {
        categoriaService.fijarPresupuesto(gastoId, "200,00");
        var c = categoriaRepository.findById(gastoId).orElseThrow();
        assertEquals(20000L, c.getPresupuestoCent());
    }

    @Test @DisplayName("Fijar \"0\" después de tener presupuesto → presupuesto eliminado (null)")
    void fijarPresupuestoCero_eliminaElLimite() {
        categoriaService.fijarPresupuesto(gastoId, "200,00");
        categoriaService.fijarPresupuesto(gastoId, "0");
        var c = categoriaRepository.findById(gastoId).orElseThrow();
        assertNull(c.getPresupuestoCent());
    }

    @Test @DisplayName("Fijar \"\" (vacío) después de tener presupuesto → presupuesto eliminado (null)")
    void fijarPresupuestoVacio_eliminaElLimite() {
        categoriaService.fijarPresupuesto(gastoId, "200,00");
        categoriaService.fijarPresupuesto(gastoId, "");
        var c = categoriaRepository.findById(gastoId).orElseThrow();
        assertNull(c.getPresupuestoCent());
    }

    @Test @DisplayName("Fijar presupuesto a categoría INGRESO → Error: solo categorías de gasto")
    void fijarPresupuesto_categoriaIngresoLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> categoriaService.fijarPresupuesto(ingresoId, "500,00"));
        assertEquals("Solo las categorías de gasto pueden tener presupuesto.", ex.getMessage());
    }
}
