package com.misgastos.web;

import com.misgastos.servicio.Importes;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** Funciones de formato usadas desde las plantillas como ${@fmt.euros(...)}. */
@Component("fmt")
public class Formato {

    private static final Locale ES = new Locale("es", "ES");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public String euros(Long centimos) {
        return Importes.formatear(centimos == null ? 0 : centimos);
    }

    public String fecha(LocalDate fecha) {
        return fecha.format(FECHA);
    }

    public String mes(YearMonth mes) {
        return mes.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, ES) + " " + mes.getYear();
    }
}
