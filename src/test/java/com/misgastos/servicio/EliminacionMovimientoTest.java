package com.misgastos.servicio;

/**
 * PRIORIDAD MEDIA — TEST DE INTEGRACIÓN
 * Funcionalidad: Eliminación de movimiento
 *
 * Verifica que al eliminar un movimiento existente desaparece de la base
 * de datos y que intentar eliminar un ID inexistente lanza el error esperado.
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
@TestInfo(prioridad = "MEDIA", tipo = "TEST DE INTEGRACIÓN", funcionalidad = "Eliminación de movimiento")
class EliminacionMovimientoTest extends BaseTest {

    @Autowired private MovimientoService movimientoService;
    @Autowired private CategoriaService categoriaService;
    private Long categoriaGastoId;

    @BeforeEach
    void setup() {
        movimientoRepository.deleteAll();
        categoriaRepository.deleteAll();
        categoriaGastoId = categoriaService.crear("Alimentación", "GASTO").getId();
    }

    private Long crearMovimiento() {
        MovimientoForm f = new MovimientoForm();
        f.setTipo("GASTO"); f.setImporte("30,00"); f.setFecha("2025-06-01"); f.setCategoriaId(categoriaGastoId);
        return movimientoService.crear(f).getId();
    }

    @Test @DisplayName("Eliminar movimiento existente → consultarlo lanza Error: no existe")
    void eliminar_movimientoDesaparece() {
        Long id = crearMovimiento();
        movimientoService.eliminar(id);
        var ex = assertThrows(ErrorValidacion.class, () -> movimientoService.obtener(id));
        assertEquals("El movimiento no existe.", ex.getMessage());
    }

    @Test @DisplayName("Eliminar movimiento → lista queda vacía")
    void eliminar_listaQuedaVacia() {
        Long id = crearMovimiento();
        movimientoService.eliminar(id);
        assertEquals(0, movimientoService.listar(null, null, null).size());
    }

    @Test @DisplayName("Eliminar ID inexistente (999) → Error: el movimiento no existe")
    void eliminar_idInexistenteLanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> movimientoService.eliminar(999L));
        assertEquals("El movimiento no existe.", ex.getMessage());
    }
}
