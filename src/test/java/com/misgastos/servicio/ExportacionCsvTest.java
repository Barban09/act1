package com.misgastos.servicio;

/**
 * PRIORIDAD MEDIA — TEST UNITARIO
 * Funcionalidad: Exportación de movimientos a CSV
 *
 * Verifica el formato del archivo CSV generado: cabecera correcta, una fila
 * por movimiento, campos separados por punto y coma, y escapado de descripciones
 * que contienen el separador.
 */

import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import com.misgastos.modelo.Categoria;
import com.misgastos.modelo.Movimiento;
import com.misgastos.modelo.Tipo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(prioridad = "MEDIA", tipo = "TEST UNITARIO", funcionalidad = "Exportación de movimientos a CSV")
class ExportacionCsvTest {

    private Categoria categoria(String nombre, Tipo tipo) { return new Categoria(nombre, tipo); }
    private Movimiento movimiento(Tipo tipo, long importeCent, String fecha, Categoria cat, String desc) {
        return new Movimiento(tipo, importeCent, LocalDate.parse(fecha), cat, desc);
    }

    @Test @DisplayName("Lista vacía → solo cabecera: fecha;tipo;categoria;importe;descripcion")
    void exportar_incluyeCabeceraCorrect() {
        assertTrue(MovimientoService.exportarCsv(List.of()).startsWith("fecha;tipo;categoria;importe;descripcion"));
    }

    @Test @DisplayName("Movimiento (GASTO, 2550, 2025-06-15, Alimentación) → fila con todos los campos")
    void exportar_filaConDatosCorrectos() {
        var cat = categoria("Alimentación", Tipo.GASTO);
        var m = movimiento(Tipo.GASTO, 2550L, "2025-06-15", cat, "Supermercado");
        String csv = MovimientoService.exportarCsv(List.of(m));
        assertTrue(csv.contains("2025-06-15"));
        assertTrue(csv.contains("gasto"));
        assertTrue(csv.contains("Alimentación"));
        assertTrue(csv.contains("25,50"));
        assertTrue(csv.contains("Supermercado"));
    }

    @Test @DisplayName("Descripción \"Compra; mercado\" (con punto y coma) → escapada entre comillas")
    void exportar_descripcionConPuntoYComaSeEscapa() {
        var cat = categoria("Varios", Tipo.GASTO);
        var m = movimiento(Tipo.GASTO, 1000L, "2025-06-01", cat, "Compra; mercado");
        assertTrue(MovimientoService.exportarCsv(List.of(m)).contains("\"Compra; mercado\""));
    }

    @Test @DisplayName("Lista vacía → 1 sola línea (cabecera)")
    void exportar_listaVaciaDevuelveSoloCabecera() {
        assertEquals(1, MovimientoService.exportarCsv(List.of()).lines().filter(l -> !l.isBlank()).count());
    }

    @Test @DisplayName("Lista con 2 movimientos → 3 líneas (cabecera + 2 filas)")
    void exportar_variosMovimientosGeneraVariasFilas() {
        var cat = categoria("Nómina", Tipo.INGRESO);
        var m1 = movimiento(Tipo.INGRESO, 150000L, "2025-06-01", cat, "Junio");
        var m2 = movimiento(Tipo.INGRESO, 150000L, "2025-07-01", cat, "Julio");
        assertEquals(3, MovimientoService.exportarCsv(List.of(m1, m2)).lines().filter(l -> !l.isBlank()).count());
    }
}
