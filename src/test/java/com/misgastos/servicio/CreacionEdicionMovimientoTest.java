package com.misgastos.servicio;

/**
 * PRIORIDAD MEDIA — TEST DE INTEGRACIÓN
 * Funcionalidad: Creación y edición de movimiento
 *
 * Verifica que un movimiento válido se guarda correctamente y que sus campos
 * (importe, fecha, descripción) pueden editarse. Comprueba también que editar
 * un ID inexistente lanza el error correspondiente.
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
@TestInfo(prioridad = "MEDIA", tipo = "TEST DE INTEGRACIÓN", funcionalidad = "Creación y edición de movimiento")
class CreacionEdicionMovimientoTest extends BaseTest {

    @Autowired private MovimientoService movimientoService;
    @Autowired private CategoriaService categoriaService;
    private Long categoriaGastoId;

    @BeforeEach
    void setup() {
        movimientoRepository.deleteAll();
        categoriaRepository.deleteAll();
        categoriaGastoId = categoriaService.crear("Alimentación", "GASTO").getId();
    }

    private MovimientoForm form(String importe, String fecha, String descripcion) {
        MovimientoForm f = new MovimientoForm();
        f.setTipo("GASTO"); f.setImporte(importe); f.setFecha(fecha);
        f.setCategoriaId(categoriaGastoId); f.setDescripcion(descripcion);
        return f;
    }

    @Test @DisplayName("Crear movimiento válido (\"50,00\", 2025-06-01) → guardado con id, 5000 céntimos y descripción")
    void crear_movimientoSeGuardaCorrectamente() {
        var m = movimientoService.crear(form("50,00", "2025-06-01", "Compra supermercado"));
        assertNotNull(m.getId());
        assertEquals(5000L, m.getImporteCent());
        assertEquals("2025-06-01", m.getFecha().toString());
        assertEquals("Compra supermercado", m.getDescripcion());
    }

    @Test @DisplayName("Editar importe de \"50,00\" a \"75,00\" → 7500 céntimos")
    void editar_importeCambiaCorrecto() {
        var m = movimientoService.crear(form("50,00", "2025-06-01", "Compra"));
        movimientoService.actualizar(m.getId(), form("75,00", "2025-06-01", "Compra"));
        assertEquals(7500L, movimientoService.obtener(m.getId()).getImporteCent());
    }

    @Test @DisplayName("Editar fecha de 2025-06-01 a 2025-07-15 → fecha actualizada")
    void editar_fechaCambiaCorrecto() {
        var m = movimientoService.crear(form("50,00", "2025-06-01", "Compra"));
        movimientoService.actualizar(m.getId(), form("50,00", "2025-07-15", "Compra"));
        assertEquals("2025-07-15", movimientoService.obtener(m.getId()).getFecha().toString());
    }

    @Test @DisplayName("Editar descripción a \"Compra editada\" → descripción actualizada")
    void editar_descripcionCambiaCorrecto() {
        var m = movimientoService.crear(form("50,00", "2025-06-01", "Compra inicial"));
        movimientoService.actualizar(m.getId(), form("50,00", "2025-06-01", "Compra editada"));
        assertEquals("Compra editada", movimientoService.obtener(m.getId()).getDescripcion());
    }

    @Test @DisplayName("Editar ID inexistente (999) → Error: el movimiento no existe")
    void editar_idInexistenteLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> movimientoService.actualizar(999L, form("50,00", "2025-06-01", "Test")));
        assertEquals("El movimiento no existe.", ex.getMessage());
    }
}
