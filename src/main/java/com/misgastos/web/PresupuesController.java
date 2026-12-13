package com.misgastos.web;

import com.misgastos.modelo.Categoria;
import com.misgastos.modelo.Tipo;
import com.misgastos.servicio.CategoriaService;
import com.misgastos.servicio.ErrorValidacion;
import com.misgastos.servicio.ResumenService;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/presupues")
public class PresupuesController {

    private final ResumenService resumen;
    private final CategoriaService categorias;

    public PresupuesController(ResumenService resumen, CategoriaService categorias) {
        this.resumen = resumen;
        this.categorias = categorias;
    }

    @GetMapping
    public String ver(Model model) {
        var r = resumen.resumen(YearMonth.now());
        var catsConPresupuesto = r.categorias().stream()
                .filter(c -> c.presupuestoCent() != null)
                .toList();
        long totalPresupuesto = catsConPresupuesto.stream()
                .mapToLong(ResumenService.LineaCategoria::presupuestoCent).sum();
        long totalGastado = catsConPresupuesto.stream()
                .mapToLong(ResumenService.LineaCategoria::gastadoCent).sum();
        long restante = totalPresupuesto - totalGastado;
        int porcentajeGlobal = totalPresupuesto > 0
                ? (int) Math.min(100, totalGastado * 100 / totalPresupuesto) : 0;

        model.addAttribute("categorias", r.categorias());
        model.addAttribute("categoriasForm", categorias.listar(Tipo.GASTO));
        model.addAttribute("totalPresupuesto", totalPresupuesto);
        model.addAttribute("totalGastado", totalGastado);
        model.addAttribute("restante", restante);
        model.addAttribute("porcentajeGlobal", porcentajeGlobal);
        model.addAttribute("mes", r.mes());
        return "presupues";
    }

    @PostMapping("/nueva-categoria")
    public String nuevaCategoria(@RequestParam(required = false) String nombre,
                                 @RequestParam(required = false) String tipo,
                                 @RequestParam(required = false) String presupuesto,
                                 RedirectAttributes flash) {
        try {
            var cat = categorias.crear(nombre, tipo);
            if (presupuesto != null && !presupuesto.isBlank()) {
                categorias.fijarPresupuesto(cat.getId(), presupuesto);
            }
            flash.addFlashAttribute("ok", "Categoría «" + (nombre != null ? nombre.trim() : "") + "» creada.");
        } catch (ErrorValidacion e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/presupues";
    }

    @PostMapping
    public String guardar(@RequestParam Map<String, String> campos, RedirectAttributes flash) {
        List<String> errores = new ArrayList<>();
        for (Categoria c : categorias.listar(Tipo.GASTO)) {
            String clave = "p_" + c.getId();
            if (!campos.containsKey(clave)) continue;
            try {
                categorias.fijarPresupuesto(c.getId(), campos.get(clave));
            } catch (ErrorValidacion e) {
                errores.add(c.getNombre() + ": " + e.getMessage());
            }
        }
        if (errores.isEmpty()) {
            flash.addFlashAttribute("ok", "Presupuestos guardados.");
        } else {
            flash.addFlashAttribute("error", String.join(" ", errores));
        }
        return "redirect:/presupues";
    }
}
