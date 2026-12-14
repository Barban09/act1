package com.misgastos.servicio;

/**
 * PRIORIDAD ALTA — TEST DE INTEGRACIÓN
 * Funcionalidad: Validación de movimientos
 *
 * Verifica que solo se aceptan movimientos con importe, fecha, tipo y categoría
 * válidos, y que se rechazan entradas incorrectas con el error correspondiente.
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
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(prioridad = "ALTA", tipo = "TEST DE INTEGRACIÓN", funcionalidad = "Validación de movimientos")
class MovimientoServiceTest extends BaseTest {

    @Autowired private MovimientoService movimientoService;
    @Autowired private CategoriaService categoriaService;

    private Long categoriaGastoId;
    private Long categoriaIngresoId;

    @BeforeEach
    void crearCategorias() {
        movimientoRepository.deleteAll();
        categoriaRepository.deleteAll();
        categoriaGastoId = categoriaService.crear("Alimentación", "GASTO").getId();
        categoriaIngresoId = categoriaService.crear("Nómina", "INGRESO").getId();
    }

    private MovimientoForm form(String tipo, String importe, String fecha, Long categoriaId) {
        MovimientoForm f = new MovimientoForm();
        f.setTipo(tipo);
        f.setImporte(importe);
        f.setFecha(fecha);
        f.setCategoriaId(categoriaId);
        return f;
    }

    @Test @DisplayName("Gasto válido (\"25.50\", fecha correcta, categoría GASTO) → guardado con 2550 céntimos")
    void crear_movimientoValidoSeGuarda() {
        var m = movimientoService.crear(form("GASTO", "25.50", "2025-06-15", categoriaGastoId));
        assertNotNull(m.getId());
        assertEquals(2550L, m.getImporteCent());
        assertEquals(Tipo.GASTO, m.getTipo());
    }

    @Test @DisplayName("Ingreso válido (\"1500\", fecha correcta, categoría INGRESO) → guardado con 150000 céntimos")
    void crear_ingresoValidoSeGuarda() {
        var m = movimientoService.crear(form("INGRESO", "1500", "2025-06-01", categoriaIngresoId));
        assertEquals(150000L, m.getImporteCent());
        assertEquals(Tipo.INGRESO, m.getTipo());
    }

    @Test @DisplayName("Importe vacío \"\" → Error: importe obligatorio")
    void crear_importeVacioLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> movimientoService.crear(form("GASTO", "", "2025-06-15", categoriaGastoId)));
        assertEquals("El importe es obligatorio.", ex.getMessage());
    }

    @Test @DisplayName("Importe negativo \"-10\" → Error: debe ser mayor que 0")
    void crear_importeNegativoLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> movimientoService.crear(form("GASTO", "-10", "2025-06-15", categoriaGastoId)));
        assertEquals("El importe debe ser mayor que 0.", ex.getMessage());
    }

    @Test @DisplayName("Importe texto \"abc\" → Error: debe ser un número")
    void crear_importeTextoLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> movimientoService.crear(form("GASTO", "abc", "2025-06-15", categoriaGastoId)));
        assertEquals("El importe debe ser un número.", ex.getMessage());
    }

    @Test @DisplayName("Tipo \"AHORRO\" → Error: tipo inválido")
    void crear_tipoInvalidoLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> movimientoService.crear(form("AHORRO", "10", "2025-06-15", categoriaGastoId)));
        assertEquals("El tipo debe ser gasto o ingreso.", ex.getMessage());
    }

    @Test @DisplayName("Fecha vacía \"\" → Error: fecha no válida")
    void crear_fechaVaciaLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> movimientoService.crear(form("GASTO", "10", "", categoriaGastoId)));
        assertEquals("La fecha no es válida (formato AAAA-MM-DD).", ex.getMessage());
    }

    @Test @DisplayName("Fecha \"15/06/2025\" (formato incorrecto) → Error: fecha no válida")
    void crear_fechaFormatoIncorrectoLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> movimientoService.crear(form("GASTO", "10", "15/06/2025", categoriaGastoId)));
        assertEquals("La fecha no es válida (formato AAAA-MM-DD).", ex.getMessage());
    }

    @Test @DisplayName("Sin categoría (null) → Error: elige una categoría")
    void crear_sinCategoriaLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> movimientoService.crear(form("GASTO", "10", "2025-06-15", null)));
        assertEquals("Elige una categoría.", ex.getMessage());
    }

    @Test @DisplayName("Categoría de tipo INGRESO con movimiento GASTO → Error: tipo incompatible")
    void crear_categoriaTipoDistintoLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> movimientoService.crear(form("GASTO", "10", "2025-06-15", categoriaIngresoId)));
        assertTrue(ex.getMessage().contains("ingreso"));
    }
}
