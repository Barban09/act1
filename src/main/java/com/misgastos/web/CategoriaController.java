package com.misgastos.web;

import com.misgastos.servicio.CategoriaService;
import com.misgastos.servicio.ErrorValidacion;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categorias;

    public CategoriaController(CategoriaService categorias) {
        this.categorias = categorias;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("seccion", "categorias");
        model.addAttribute("categorias", categorias.listar());
        return "categorias";
    }

    @PostMapping
    public String crear(@RequestParam(required = false) String nombre, @RequestParam(required = false) String tipo,
                        RedirectAttributes flash) {
        return ejecutar(flash, "Categoría creada.", () -> categorias.crear(nombre, tipo));
    }

    @PostMapping("/{id}/renombrar")
    public String renombrar(@PathVariable Long id, @RequestParam(required = false) String nombre, RedirectAttributes flash) {
        return ejecutar(flash, "Categoría renombrada.", () -> categorias.renombrar(id, nombre));
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        return ejecutar(flash, "Categoría eliminada.", () -> categorias.eliminar(id));
    }

    private String ejecutar(RedirectAttributes flash, String exito, Runnable accion) {
        try {
            accion.run();
            flash.addFlashAttribute("ok", exito);
        } catch (ErrorValidacion e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/categorias";
    }
}
