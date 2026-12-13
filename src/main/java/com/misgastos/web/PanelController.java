package com.misgastos.web;

import com.misgastos.servicio.ErrorValidacion;
import com.misgastos.servicio.MovimientoService;
import com.misgastos.servicio.ResumenService;
import com.misgastos.servicio.Validaciones;
import java.time.YearMonth;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PanelController {

    private final ResumenService resumen;
    private final MovimientoService movimientos;
    private final Formato fmt;

    public PanelController(ResumenService resumen, MovimientoService movimientos, Formato fmt) {
        this.resumen = resumen;
        this.movimientos = movimientos;
        this.fmt = fmt;
    }

    @GetMapping({"/app", "/panel"})
    public String panel(@RequestParam(required = false) String mes, Model model) {
        YearMonth m = YearMonth.now();
        if (mes != null && !mes.isBlank()) {
            try {
                m = Validaciones.mes(mes);
            } catch (ErrorValidacion e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        var r = resumen.resumen(m);
        var evol = resumen.evolucion(m, 6);
        model.addAttribute("seccion", "panel");
        model.addAttribute("mes", m);
        model.addAttribute("r", r);
        model.addAttribute("tarta", r.categorias().stream().filter(c -> c.gastadoCent() > 0).toList());
        model.addAttribute("evolMeses", evol.meses().stream().map(fmt::mes).toList());
        model.addAttribute("evol", evol);
        model.addAttribute("recientes", movimientos.listar(m, null, null).stream().limit(5).toList());
        return "panel";
    }
}
