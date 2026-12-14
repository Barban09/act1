package com.misgastos.servicio;

/**
 * PRIORIDAD MEDIA — TEST DE INTEGRACIÓN
 * Funcionalidad: Resumen mensual de ingresos, gastos y balance
 *
 * Verifica que el resumen mensual calcula correctamente el total de ingresos,
 * gastos y balance, que aísla movimientos por mes y que devuelve ceros
 * cuando no hay movimientos en el período consultado.
 */

import com.misgastos.BaseTest;
import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(prioridad = "MEDIA", tipo = "TEST DE INTEGRACIÓN", funcionalidad = "Resumen mensual de ingresos, gastos y balance")
class ResumenMensualTest extends BaseTest {

    @Autowired private MovimientoService movimientoService;
    @Autowired private CategoriaService categoriaService;
    @Autowired private ResumenService resumenService;
    private Long gastoId;
    private Long ingresoId;

    @BeforeEach
    void setup() {
        movimientoRepository.deleteAll();
        categoriaRepository.deleteAll();
        gastoId = categoriaService.crear("Alimentación", "GASTO").getId();
        ingresoId = categoriaService.crear("Nómina", "INGRESO").getId();
    }

    private void crearMovimiento(String tipo, String importe, String fecha, Long categoriaId) {
        MovimientoForm f = new MovimientoForm();
        f.setTipo(tipo); f.setImporte(importe); f.setFecha(fecha); f.setCategoriaId(categoriaId);
        movimientoService.crear(f);
    }

    @Test @DisplayName("Dos ingresos (1500 + 500) en junio → total ingresos: 200000 céntimos")
    void resumen_calculaIngresosCorrectamente() {
        crearMovimiento("INGRESO", "1500,00", "2025-06-01", ingresoId);
        crearMovimiento("INGRESO", "500,00", "2025-06-15", ingresoId);
        assertEquals(200000L, resumenService.resumen(YearMonth.of(2025, 6)).ingresosCent());
    }

    @Test @DisplayName("Dos gastos (100 + 50) en junio → total gastos: 15000 céntimos")
    void resumen_calculaGastosCorrectamente() {
        crearMovimiento("GASTO", "100,00", "2025-06-10", gastoId);
        crearMovimiento("GASTO", "50,00", "2025-06-20", gastoId);
        assertEquals(15000L, resumenService.resumen(YearMonth.of(2025, 6)).gastosCent());
    }

    @Test @DisplayName("Ingreso 1000 − Gasto 300 → balance: 70000 céntimos")
    void resumen_calculaBalanceCorrectamente() {
        crearMovimiento("INGRESO", "1000,00", "2025-06-01", ingresoId);
        crearMovimiento("GASTO", "300,00", "2025-06-10", gastoId);
        assertEquals(70000L, resumenService.resumen(YearMonth.of(2025, 6)).balanceCent());
    }

    @Test @DisplayName("Mes sin movimientos → ingresos, gastos y balance en 0")
    void resumen_mesSinMovimientosDevuelveCeros() {
        var r = resumenService.resumen(YearMonth.of(2025, 1));
        assertEquals(0L, r.ingresosCent());
        assertEquals(0L, r.gastosCent());
        assertEquals(0L, r.balanceCent());
    }

    @Test @DisplayName("Gasto de mayo consultado en junio → gastos de junio: 0")
    void resumen_noInclujeMovimientosDeOtroMes() {
        crearMovimiento("GASTO", "200,00", "2025-05-15", gastoId);
        assertEquals(0L, resumenService.resumen(YearMonth.of(2025, 6)).gastosCent());
    }
}
