package com.misgastos;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import com.misgastos.repositorio.CategoriaRepository;
import com.misgastos.repositorio.MovimientoRepository;
import com.misgastos.repositorio.UsuarioRepository;
import com.misgastos.servicio.UsuarioService;

/**
 * Clase base para tests de integración.
 *
 * - @SpringBootTest levanta el contexto completo con H2 en memoria.
 * - MockMvc se construye desde el WebApplicationContext (compatible con Spring Boot 4.x).
 * - @Transactional garantiza que cada test se revierte al finalizar,
 *   dejando la BD limpia para el siguiente test.
 */
@SpringBootTest
@Transactional
public abstract class BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    protected UsuarioRepository usuarioRepository;

    @Autowired
    protected CategoriaRepository categoriaRepository;

    @Autowired
    protected MovimientoRepository movimientoRepository;

    @Autowired
    protected UsuarioService usuarioService;

    protected MockMvc mockMvc;

    /** Sesión simulada con un usuario autenticado, lista para usar en tests. */
    protected MockHttpSession sessionAutenticada;

    @BeforeEach
    void configurarEntorno() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .build();

        // Crea un usuario de prueba y simula su sesión HTTP
        var usuario = usuarioService.registrar("Usuario Test", "test@test.com", "Test1234!");
        sessionAutenticada = new MockHttpSession();
        sessionAutenticada.setAttribute("usuarioId", usuario.getId());
        sessionAutenticada.setAttribute("usuarioNombre", usuario.getNombre());
    }
}
