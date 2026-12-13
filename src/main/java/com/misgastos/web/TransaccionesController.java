package com.misgastos.web;

import com.misgastos.modelo.Movimiento;
import com.misgastos.modelo.Tipo;
import com.misgastos.servicio.CategoriaService;
import com.misgastos.servicio.ErrorValidacion;
import com.misgastos.servicio.MovimientoService;
import com.misgastos.servicio.Validaciones;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/transacciones")
public class TransaccionesController {

    private final MovimientoService movimientos;
    private final CategoriaService categorias;

    public TransaccionesController(MovimientoService movimientos, CategoriaService categorias) {
        this.movimientos = movimientos;
        this.categorias = categorias;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String mes,
                         @RequestParam(required = false) String tipo,
                         @RequestParam(required = false) Long categoriaId,
                         Model model) {
        List<Movimiento> lista = List.of();
        try {
            YearMonth m = mes == null || mes.isBlank() ? null : Validaciones.mes(mes);
            Tipo t = tipo == null || tipo.isBlank() ? null : Validaciones.tipo(tipo);
            lista = movimientos.listar(m, t, categoriaId);
        } catch (ErrorValidacion e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("movimientos", lista);
        model.addAttribute("mes", mes == null ? "" : mes);
        model.addAttribute("tipo", tipo == null ? "" : tipo);
        model.addAttribute("categoriaId", categoriaId);
        model.addAttribute("categorias", categorias.listar());
        model.addAttribute("totalGastos", lista.stream().filter(Movimiento::isGasto).mapToLong(Movimiento::getImporteCent).sum());
        model.addAttribute("totalIngresos", lista.stream().filter(m2 -> !m2.isGasto()).mapToLong(Movimiento::getImporteCent).sum());
        return "transacciones";
    }
}
