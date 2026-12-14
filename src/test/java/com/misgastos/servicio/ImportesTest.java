package com.misgastos.servicio;

/**
 * PRIORIDAD ALTA — TEST UNITARIO
 * Funcionalidad: Conversión de importe a céntimos
 *
 * Verifica la conversión de texto a céntimos (coma/punto decimal, espacios,
 * negativos, nulos, máximos) y el formateo inverso de céntimos a texto.
 */

import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(
    prioridad  = "ALTA",
    tipo       = "TEST UNITARIO",
    funcionalidad = "Conversión de importe a céntimos"
)
class ImportesTest {

    // --- aCentimos: valores válidos ---

    @Test
    @DisplayName("\"5\" → 500 céntimos")
    void aCentimos_enteroSimple() {
        assertEquals(500L, Importes.aCentimos("5"));
    }

    @Test
    @DisplayName("\"12.50\" (punto decimal) → 1250 céntimos")
    void aCentimos_conPunto() {
        assertEquals(1250L, Importes.aCentimos("12.50"));
    }

    @Test
    @DisplayName("\"12,50\" (coma decimal) → 1250 céntimos")
    void aCentimos_conComa() {
        assertEquals(1250L, Importes.aCentimos("12,50"));
    }

    @Test
    @DisplayName("\"1.5\" (un decimal) → 150 céntimos")
    void aCentimos_unDecimal() {
        assertEquals(150L, Importes.aCentimos("1.5"));
    }

    @Test
    @DisplayName("\"10000\" (ceros trailing) → 1000000 céntimos")
    void aCentimos_cerosTrailing() {
        assertEquals(1000000L, Importes.aCentimos("10000"));
    }

    @Test
    @DisplayName("\"  9.99  \" (con espacios) → 999 céntimos")
    void aCentimos_espaciosAlrededor() {
        assertEquals(999L, Importes.aCentimos("  9.99  "));
    }

    @Test
    @DisplayName("\"1000000000\" (valor máximo) → 100000000000 céntimos")
    void aCentimos_valorMaximo() {
        assertEquals(100000000000L, Importes.aCentimos("1000000000"));
    }

    // --- aCentimos: valores inválidos ---

    @Test
    @DisplayName("null → Error: importe obligatorio")
    void aCentimos_nulo_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Importes.aCentimos(null));
        assertEquals("El importe es obligatorio.", ex.getMessage());
    }

    @Test
    @DisplayName("\"   \" (vacío) → Error: importe obligatorio")
    void aCentimos_vacio_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Importes.aCentimos("   "));
        assertEquals("El importe es obligatorio.", ex.getMessage());
    }

    @Test
    @DisplayName("\"abc\" (texto) → Error: debe ser un número")
    void aCentimos_texto_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Importes.aCentimos("abc"));
        assertEquals("El importe debe ser un número.", ex.getMessage());
    }

    @Test
    @DisplayName("\"0\" → Error: debe ser mayor que 0")
    void aCentimos_cero_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Importes.aCentimos("0"));
        assertEquals("El importe debe ser mayor que 0.", ex.getMessage());
    }

    @Test
    @DisplayName("\"-5\" (negativo) → Error: debe ser mayor que 0")
    void aCentimos_negativo_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Importes.aCentimos("-5"));
        assertEquals("El importe debe ser mayor que 0.", ex.getMessage());
    }

    @Test
    @DisplayName("\"1.123\" (3 decimales) → Error: máximo 2 decimales")
    void aCentimos_tresDecimales_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Importes.aCentimos("1.123"));
        assertEquals("El importe admite como máximo 2 decimales.", ex.getMessage());
    }

    @Test
    @DisplayName("\"1000000001\" (supera máximo) → Error: importe demasiado grande")
    void aCentimos_superaMaximo_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Importes.aCentimos("1000000001"));
        assertEquals("El importe es demasiado grande.", ex.getMessage());
    }

    // --- formatear ---

    @Test
    @DisplayName("100 céntimos → \"1,00 €\"")
    void formatear_entero() {
        assertEquals("1,00 €", Importes.formatear(100L));
    }

    @Test
    @DisplayName("1250 céntimos → \"12,50 €\"")
    void formatear_conCentimos() {
        assertEquals("12,50 €", Importes.formatear(1250L));
    }

    @Test
    @DisplayName("123456 céntimos → \"1.234,56 €\" (separador de miles)")
    void formatear_separadorMiles() {
        assertEquals("1.234,56 €", Importes.formatear(123456L));
    }

    // --- paraFormulario ---

    @Test
    @DisplayName("null → \"\" (cadena vacía)")
    void paraFormulario_nulo_devuelveVacio() {
        assertEquals("", Importes.paraFormulario(null));
    }

    @Test
    @DisplayName("1250 céntimos → \"12,50\"")
    void paraFormulario_convierte() {
        assertEquals("12,50", Importes.paraFormulario(1250L));
    }

    @Test
    @DisplayName("500 céntimos → \"5,00\"")
    void paraFormulario_entero() {
        assertEquals("5,00", Importes.paraFormulario(500L));
    }
}
