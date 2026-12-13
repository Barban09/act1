package com.misgastos.web;

import com.misgastos.modelo.Movimiento;
import com.misgastos.modelo.Tipo;
import com.misgastos.servicio.CategoriaService;
import com.misgastos.servicio.ErrorValidacion;
import com.misgastos.servicio.MovimientoForm;
import com.misgastos.servicio.MovimientoService;
import com.misgastos.servicio.Validaciones;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/movimientos")
public class MovimientoController {

    private final MovimientoService movimientos;
    private final CategoriaService categorias;

    public MovimientoController(MovimientoService movimientos, CategoriaService categorias) {
        this.movimientos = movimientos;
        this.categorias = categorias;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String mes,
                         @RequestParam(required = false) String tipo,
                         @RequestParam(required = false) Long categoriaId,
                         Model model) {
        // Sin parámetro "mes" se muestra el mes actual; con "mes=" vacío, todos los meses.
        String mesTexto = mes == null ? YearMonth.now().toString() : mes;
        List<Movimiento> lista = List.of();
        try {
            lista = filtrar(mesTexto, tipo, categoriaId);
        } catch (ErrorValidacion e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("seccion", "movimientos");
        model.addAttribute("movimientos", lista);
        model.addAttribute("mes", mesTexto);
        model.addAttribute("tipo", tipo == null ? "" : tipo);
        model.addAttribute("categoriaId", categoriaId);
        model.addAttribute("categorias", categorias.listar());
        model.addAttribute("totalGastos", lista.stream().filter(Movimiento::isGasto).mapToLong(Movimiento::getImporteCent).sum());
        model.addAttribute("totalIngresos", lista.stream().filter(m -> !m.isGasto()).mapToLong(Movimiento::getImporteCent).sum());
        return "movimientos";
    }

    @GetMapping("/exportar")
    public ResponseEntity<byte[]> exportar(@RequestParam(required = false) String mes,
                                           @RequestParam(required = false) String tipo,
                                           @RequestParam(required = false) Long categoriaId) {
        String csv = "﻿" + MovimientoService.exportarCsv(filtrar(mes, tipo, categoriaId));
        String nombre = "movimientos_" + (mes == null || mes.isBlank() ? "todos" : mes) + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nombre)
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/nuevo")
    public String nuevo(@RequestParam(defaultValue = "GASTO") String tipo, Model model) {
        MovimientoForm form = new MovimientoForm();
        form.setTipo(tipo);
        return formulario(model, form, null);
    }

    @PostMapping("/nuevo")
    public String crear(@ModelAttribute MovimientoForm form, Model model, RedirectAttributes flash) {
        try {
            Movimiento m = movimientos.crear(form);
            flash.addFlashAttribute("ok", "Movimiento guardado.");
            return "redirect:/movimientos?mes=" + YearMonth.from(m.getFecha());
        } catch (ErrorValidacion e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, form, null);
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        return formulario(model, MovimientoForm.desde(buscar(id)), id);
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @ModelAttribute MovimientoForm form,
                             Model model, RedirectAttributes flash) {
        buscar(id);
        try {
            movimientos.actualizar(id, form);
            flash.addFlashAttribute("ok", "Movimiento actualizado.");
            return "redirect:/movimientos?mes=" + Validaciones.fecha(form.getFecha()).toString().substring(0, 7);
        } catch (ErrorValidacion e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, form, id);
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash,
                           @RequestHeader(value = "Referer", required = false) String referer) {
        try {
            movimientos.eliminar(id);
            flash.addFlashAttribute("ok", "Movimiento eliminado.");
        } catch (ErrorValidacion e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + (referer != null && referer.contains("/movimientos") ? referer : "/movimientos");
    }

    private List<Movimiento> filtrar(String mes, String tipo, Long categoriaId) {
        YearMonth m = mes == null || mes.isBlank() ? null : Validaciones.mes(mes);
        Tipo t = tipo == null || tipo.isBlank() ? null : Validaciones.tipo(tipo);
        return movimientos.listar(m, t, categoriaId);
    }

    private Movimiento buscar(Long id) {
        try {
            return movimientos.obtener(id);
        } catch (ErrorValidacion e) {
            throw new NoEncontrado();
        }
    }

    private String formulario(Model model, MovimientoForm form, Long id) {
        model.addAttribute("seccion", "movimientos");
        model.addAttribute("form", form);
        model.addAttribute("idEditar", id);
        model.addAttribute("categorias", categorias.listar());
        return "form-movimiento";
    }
}
