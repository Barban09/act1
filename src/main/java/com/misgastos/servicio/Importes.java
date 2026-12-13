package com.misgastos.servicio;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Conversión entre texto en euros y céntimos. */
public final class Importes {

    private static final BigDecimal MAXIMO = new BigDecimal("1000000000");

    private Importes() {
    }

    /** "12,50" o "12.5" -> 1250. Lanza ErrorValidacion si no es un importe válido. */
    public static long aCentimos(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new ErrorValidacion("El importe es obligatorio.");
        }
        BigDecimal valor;
        try {
            valor = new BigDecimal(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ErrorValidacion("El importe debe ser un número.");
        }
        if (valor.signum() <= 0) {
            throw new ErrorValidacion("El importe debe ser mayor que 0.");
        }
        if (valor.scale() > 2 && valor.stripTrailingZeros().scale() > 2) {
            throw new ErrorValidacion("El importe admite como máximo 2 decimales.");
        }
        if (valor.compareTo(MAXIMO) > 0) {
            throw new ErrorValidacion("El importe es demasiado grande.");
        }
        return valor.movePointRight(2).longValueExact();
    }

    /** 1234567 -> "12.345,67 €" */
    public static String formatear(long centimos) {
        DecimalFormat f = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(new Locale("es", "ES")));
        return f.format(BigDecimal.valueOf(centimos, 2)) + " €";
    }

    /** 1250 -> "12,50" (para rellenar formularios). */
    public static String paraFormulario(Long centimos) {
        if (centimos == null) {
            return "";
        }
        return BigDecimal.valueOf(centimos, 2).toPlainString().replace(".", ",");
    }
}
