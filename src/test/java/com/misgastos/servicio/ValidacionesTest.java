package com.misgastos.servicio;

/**
 * PRIORIDAD ALTA — TEST UNITARIO
 * Funcionalidad: Validación de tipo, fecha y mes
 *
 * Verifica que los métodos de validación aceptan valores correctos y
 * lanzan ErrorValidacion ante entradas inválidas, nulas o con formato incorrecto.
 */

import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import com.misgastos.modelo.Tipo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.LocalDate;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(prioridad = "ALTA", tipo = "TEST UNITARIO", funcionalidad = "Validación de tipo, fecha y mes")
class ValidacionesTest {

    @Test @DisplayName("\"GASTO\" → Tipo.GASTO")
    void tipo_gasto_mayusculas() { assertEquals(Tipo.GASTO, Validaciones.tipo("GASTO")); }

    @Test @DisplayName("\"INGRESO\" → Tipo.INGRESO")
    void tipo_ingreso_mayusculas() { assertEquals(Tipo.INGRESO, Validaciones.tipo("INGRESO")); }

    @Test @DisplayName("\"gasto\" (minúsculas) → Tipo.GASTO")
    void tipo_gasto_minusculas() { assertEquals(Tipo.GASTO, Validaciones.tipo("gasto")); }

    @Test @DisplayName("\"Ingreso\" (mixto) → Tipo.INGRESO")
    void tipo_ingreso_mixto() { assertEquals(Tipo.INGRESO, Validaciones.tipo("Ingreso")); }

    @Test @DisplayName("\"  gasto  \" (con espacios) → Tipo.GASTO")
    void tipo_conEspacios() { assertEquals(Tipo.GASTO, Validaciones.tipo("  gasto  ")); }

    @Test @DisplayName("null → Error: tipo inválido")
    void tipo_nulo_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.tipo(null));
        assertEquals("El tipo debe ser gasto o ingreso.", ex.getMessage());
    }

    @Test @DisplayName("\"\" (vacío) → Error: tipo inválido")
    void tipo_vacio_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.tipo(""));
        assertEquals("El tipo debe ser gasto o ingreso.", ex.getMessage());
    }

    @Test @DisplayName("\"ahorro\" → Error: tipo inválido")
    void tipo_invalido_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.tipo("ahorro"));
        assertEquals("El tipo debe ser gasto o ingreso.", ex.getMessage());
    }

    @Test @DisplayName("\"2025-06-15\" → LocalDate(2025,6,15)")
    void fecha_formatoISO() { assertEquals(LocalDate.of(2025, 6, 15), Validaciones.fecha("2025-06-15")); }

    @Test @DisplayName("\"  2024-01-01  \" (con espacios) → LocalDate(2024,1,1)")
    void fecha_conEspacios() { assertEquals(LocalDate.of(2024, 1, 1), Validaciones.fecha("  2024-01-01  ")); }

    @Test @DisplayName("null → Error: fecha no válida")
    void fecha_nula_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.fecha(null));
        assertEquals("La fecha no es válida (formato AAAA-MM-DD).", ex.getMessage());
    }

    @Test @DisplayName("\"\" (vacío) → Error: fecha no válida")
    void fecha_vacia_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.fecha(""));
        assertEquals("La fecha no es válida (formato AAAA-MM-DD).", ex.getMessage());
    }

    @Test @DisplayName("\"15/06/2025\" (formato incorrecto) → Error: fecha no válida")
    void fecha_formatoInvalido_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.fecha("15/06/2025"));
        assertEquals("La fecha no es válida (formato AAAA-MM-DD).", ex.getMessage());
    }

    @Test @DisplayName("\"2025\" (solo año) → Error: fecha no válida")
    void fecha_soloAnio_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.fecha("2025"));
        assertEquals("La fecha no es válida (formato AAAA-MM-DD).", ex.getMessage());
    }

    @Test @DisplayName("\"2025-06\" → YearMonth(2025,6)")
    void mes_formatoISO() { assertEquals(YearMonth.of(2025, 6), Validaciones.mes("2025-06")); }

    @Test @DisplayName("\"  2024-12  \" (con espacios) → YearMonth(2024,12)")
    void mes_conEspacios() { assertEquals(YearMonth.of(2024, 12), Validaciones.mes("  2024-12  ")); }

    @Test @DisplayName("null → Error: mes no válido")
    void mes_nulo_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.mes(null));
        assertEquals("El mes no es válido (formato AAAA-MM).", ex.getMessage());
    }

    @Test @DisplayName("\"\" (vacío) → Error: mes no válido")
    void mes_vacio_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.mes(""));
        assertEquals("El mes no es válido (formato AAAA-MM).", ex.getMessage());
    }

    @Test @DisplayName("\"06/2025\" (formato incorrecto) → Error: mes no válido")
    void mes_formatoInvalido_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.mes("06/2025"));
        assertEquals("El mes no es válido (formato AAAA-MM).", ex.getMessage());
    }

    @Test @DisplayName("\"2025-06-15\" (con día) → Error: mes no válido")
    void mes_conDia_lanzaError() {
        var ex = assertThrows(ErrorValidacion.class, () -> Validaciones.mes("2025-06-15"));
        assertEquals("El mes no es válido (formato AAAA-MM).", ex.getMessage());
    }
}
