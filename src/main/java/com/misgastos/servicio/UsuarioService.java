package com.misgastos.servicio;

import com.misgastos.modelo.Usuario;
import com.misgastos.repositorio.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository repo) {
        this.repo = repo;
    }

    public Usuario registrar(String nombre, String email, String password) {
        if (repo.existsByEmail(email)) {
            throw new ErrorValidacion("Ya existe una cuenta con ese correo electrónico.");
        }
        if (password == null || password.length() < 6) {
            throw new ErrorValidacion("La contraseña debe tener al menos 6 caracteres.");
        }
        return repo.save(new Usuario(nombre, email, encoder.encode(password)));
    }

    public Usuario autenticar(String email, String password) {
        return repo.findByEmail(email)
                .filter(u -> encoder.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new ErrorValidacion("Correo o contraseña incorrectos."));
    }
}
