package com.misgastos.servicio;

/**
 * PRIORIDAD MEDIA — TEST DE INTEGRACIÓN
 * Funcionalidad: Filtrado de movimientos por mes/tipo/categoría
 *
 * Verifica que el listado de movimientos devuelve los resultados correctos
 * al aplicar filtros de mes, tipo (GASTO/INGRESO) o categoría,
 * y que sin filtros devuelve todos los movimientos.
 */

import com.misgastos.BaseTest;
import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import com.misgastos.modelo.Tipo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(prioridad = "MEDIA", tipo = "TEST DE INTEGRACIÓN", funcionalidad = "Filtrado de movimientos por mes/tipo/categoría")
class FiltradoMovimientosTest extends BaseTest {

    @Autowired private MovimientoService movimientoService;
    @Autowired private CategoriaService categoriaService;
    private Long gastoId;
    private Long ingresoId;

    @BeforeEach
    void setup() {
        movimientoRepository.deleteAll();
        categoriaRepository.deleteAll();
        gastoId = categoriaService.crear("Alimentación", "GASTO").getId();
        ingresoId = categoriaService.crear("Nómina", "INGRESO").getId();
        crearMovimiento("GASTO", "100", "2025-06-10", gastoId);
        crearMovimiento("GASTO", "200", "2025-06-20", gastoId);
        crearMovimiento("INGRESO", "1500", "2025-06-01", ingresoId);
        crearMovimiento("GASTO", "50", "2025-07-05", gastoId);
    }

    private void crearMovimiento(String tipo, String importe, String fecha, Long categoriaId) {
        MovimientoForm f = new MovimientoForm();
        f.setTipo(tipo); f.setImporte(importe); f.setFecha(fecha); f.setCategoriaId(categoriaId);
        movimientoService.crear(f);
    }

    @Test @DisplayName("Filtro mes=junio-2025 (3 movimientos) → devuelve 3")
    void filtrarPorMes_soloDevuelveMovimientosDeEseMes() {
        assertEquals(3, movimientoService.listar(YearMonth.of(2025, 6), null, null).size());
    }

    @Test @DisplayName("Filtro mes=julio-2025 (1 movimiento) → devuelve 1")
    void filtrarPorMes_otroMesDevuelveSoloSuyos() {
        assertEquals(1, movimientoService.listar(YearMonth.of(2025, 7), null, null).size());
    }

    @Test @DisplayName("Filtro tipo=GASTO → devuelve 3 gastos")
    void filtrarPorTipoGasto_soloDevuelveGastos() {
        var r = movimientoService.listar(null, Tipo.GASTO, null);
        assertTrue(r.stream().allMatch(m -> m.getTipo() == Tipo.GASTO));
        assertEquals(3, r.size());
    }

    @Test @DisplayName("Filtro tipo=INGRESO → devuelve 1 ingreso")
    void filtrarPorTipoIngreso_soloDevuelveIngresos() {
        var r = movimientoService.listar(null, Tipo.INGRESO, null);
        assertEquals(1, r.size());
        assertEquals(Tipo.INGRESO, r.get(0).getTipo());
    }

    @Test @DisplayName("Filtro categoría=Alimentación → devuelve 3 movimientos de esa categoría")
    void filtrarPorCategoria_soloDevuelveLosDeEsaCategoria() {
        var r = movimientoService.listar(null, null, gastoId);
        assertTrue(r.stream().allMatch(m -> m.getCategoria().getId().equals(gastoId)));
        assertEquals(3, r.size());
    }

    @Test @DisplayName("Sin filtros → devuelve los 4 movimientos")
    void sinFiltros_devuelveTodos() {
        assertEquals(4, movimientoService.listar(null, null, null).size());
    }
}
