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
public class InicioSesionController {

    private final UsuarioService usuarios;

    public InicioSesionController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/login")
    public String mostrarLogin(HttpSession session) {
        if (session.getAttribute("usuarioId") != null) {
            return "redirect:/app";
        }
        return "inicio-sesion";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String email,
                                @RequestParam String password,
                                HttpSession session,
                                Model model) {
        try {
            Usuario u = usuarios.autenticar(email, password);
            session.setAttribute("usuarioId", u.getId());
            session.setAttribute("usuarioNombre", u.getNombre());
            return "redirect:/app";
        } catch (ErrorValidacion e) {
            model.addAttribute("error", e.getMessage());
            return "inicio-sesion";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
