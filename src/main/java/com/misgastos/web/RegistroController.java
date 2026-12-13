package com.misgastos.web;

import com.misgastos.modelo.Usuario;
import com.misgastos.servicio.ErrorValidacion;
import com.misgastos.servicio.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistroController {

    private final UsuarioService usuarios;

    public RegistroController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/registro")
    public String mostrarRegistro(HttpSession session) {
        if (session.getAttribute("usuarioId") != null) {
            return "redirect:/app";
        }
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(@RequestParam String nombre,
                                   @RequestParam String email,
                                   @RequestParam String password,
                                   HttpSession session,
                                   Model model) {
        try {
            Usuario u = usuarios.registrar(nombre, email, password);
            session.setAttribute("usuarioId", u.getId());
            session.setAttribute("usuarioNombre", u.getNombre());
            return "redirect:/app";
        } catch (ErrorValidacion e) {
            model.addAttribute("error", e.getMessage());
            return "registro";
        }
    }
}
