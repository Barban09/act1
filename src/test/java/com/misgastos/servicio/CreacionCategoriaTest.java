package com.misgastos.servicio;

/**
 * PRIORIDAD MEDIA — TEST DE INTEGRACIÓN
 * Funcionalidad: Creación de nueva categoría
 *
 * Verifica que se crean categorías de tipo GASTO e INGRESO correctamente,
 * y que se rechazan nombres vacíos, demasiado largos o duplicados
 * (incluyendo duplicados ignorando mayúsculas/minúsculas).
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
@TestInfo(prioridad = "MEDIA", tipo = "TEST DE INTEGRACIÓN", funcionalidad = "Creación de nueva categoría")
class CreacionCategoriaTest extends BaseTest {

    @Autowired private CategoriaService categoriaService;

    @BeforeEach
    void setup() { movimientoRepository.deleteAll(); categoriaRepository.deleteAll(); }

    @Test @DisplayName("Crear categoría \"Transporte\" tipo GASTO → guardada correctamente")
    void crear_categoriaGastoValida() {
        var c = categoriaService.crear("Transporte", "GASTO");
        assertNotNull(c.getId());
        assertEquals("Transporte", c.getNombre());
        assertEquals(Tipo.GASTO, c.getTipo());
    }

    @Test @DisplayName("Crear categoría \"Nómina\" tipo INGRESO → guardada con tipo INGRESO")
    void crear_categoriaIngresoValida() {
        var c = categoriaService.crear("Nómina", "INGRESO");
        assertEquals(Tipo.INGRESO, c.getTipo());
    }

    @Test @DisplayName("Nombre vacío \"\" → Error: nombre obligatorio")
    void crear_nombreVacioLanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> categoriaService.crear("", "GASTO"));
        assertEquals("El nombre de la categoría es obligatorio.", ex.getMessage());
    }

    @Test @DisplayName("Nombre de 41 caracteres → Error: máximo 40 caracteres")
    void crear_nombreMasDe40CaracteresLanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> categoriaService.crear("A".repeat(41), "GASTO"));
        assertEquals("El nombre de la categoría admite como máximo 40 caracteres.", ex.getMessage());
    }

    @Test @DisplayName("Nombre duplicado exacto \"Transporte\" → Error: ya existe esa categoría")
    void crear_nombreDuplicadoLanzaError() {
        categoriaService.crear("Transporte", "GASTO");
        var ex = assertThrows(ErrorValidacion.class, () -> categoriaService.crear("Transporte", "GASTO"));
        assertTrue(ex.getMessage().contains("Transporte"));
    }

    @Test @DisplayName("Nombre duplicado en minúsculas \"transporte\" → Error: ya existe esa categoría")
    void crear_nombreDuplicadoIgnoraMayusculas() {
        categoriaService.crear("Transporte", "GASTO");
        var ex = assertThrows(ErrorValidacion.class, () -> categoriaService.crear("transporte", "GASTO"));
        assertTrue(ex.getMessage().contains("transporte"));
    }
}
