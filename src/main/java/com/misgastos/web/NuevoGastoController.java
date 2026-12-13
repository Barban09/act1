package com.misgastos.web;

import com.misgastos.servicio.CategoriaService;
import com.misgastos.servicio.ErrorValidacion;
import com.misgastos.servicio.MovimientoForm;
import com.misgastos.servicio.MovimientoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/nuevo-gasto")
public class NuevoGastoController {

    private final MovimientoService movimientos;
    private final CategoriaService categorias;

    public NuevoGastoController(MovimientoService movimientos, CategoriaService categorias) {
        this.movimientos = movimientos;
        this.categorias = categorias;
    }

    @GetMapping
    public String mostrar(Model model) {
        model.addAttribute("form", new MovimientoForm());
        model.addAttribute("categorias", categorias.listar());
        return "nuevo-gasto";
    }

    @PostMapping
    public String guardar(@ModelAttribute MovimientoForm form, Model model, RedirectAttributes flash) {
        try {
            movimientos.crear(form);
            flash.addFlashAttribute("ok", "Movimiento guardado.");
            return "redirect:/transacciones";
        } catch (ErrorValidacion e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("form", form);
            model.addAttribute("categorias", categorias.listar());
            return "nuevo-gasto";
        }
    }
}
