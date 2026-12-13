package com.misgastos.servicio;

import com.misgastos.modelo.Tipo;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/** Validaciones de texto reutilizadas por los servicios. */
public final class Validaciones {

    private Validaciones() {
    }

    public static Tipo tipo(String texto) {
        try {
            return Tipo.valueOf(texto == null ? "" : texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ErrorValidacion("El tipo debe ser gasto o ingreso.");
        }
    }

    public static LocalDate fecha(String texto) {
        try {
            return LocalDate.parse(texto == null ? "" : texto.trim());
        } catch (DateTimeParseException e) {
            throw new ErrorValidacion("La fecha no es válida (formato AAAA-MM-DD).");
        }
    }

    public static YearMonth mes(String texto) {
        try {
            return YearMonth.parse(texto == null ? "" : texto.trim());
        } catch (DateTimeParseException e) {
            throw new ErrorValidacion("El mes no es válido (formato AAAA-MM).");
        }
    }
}
