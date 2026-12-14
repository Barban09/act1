package com.misgastos.servicio;

/**
 * PRIORIDAD ALTA — TEST DE INTEGRACIÓN
 * Funcionalidad: Hasheo, verificación de contraseñas y registro duplicado
 *
 * Verifica que las contraseñas se almacenan con BCrypt, que la autenticación
 * funciona correctamente y que se rechazan registros con correo duplicado
 * o contraseña demasiado corta.
 */

import com.misgastos.BaseTest;
import com.misgastos.TestInfo;
import com.misgastos.TestResultLogger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(TestResultLogger.class)
@TestInfo(prioridad = "ALTA", tipo = "TEST DE INTEGRACIÓN", funcionalidad = "Hasheo, verificación de contraseñas y registro duplicado")
class UsuarioServiceTest extends BaseTest {

    @Test @DisplayName("Contraseña registrada no se guarda en texto plano")
    void registrar_contrasenaNoSeGuardaEnTextoPlano() {
        var usuario = usuarioService.registrar("Ana", "ana@test.com", "Segura123!");
        assertNotEquals("Segura123!", usuario.getPasswordHash());
    }

    @Test @DisplayName("Hash generado empieza por $2a$ (BCrypt)")
    void registrar_contrasenaGuardadaConBCrypt() {
        var usuario = usuarioService.registrar("Ana", "ana@test.com", "Segura123!");
        assertTrue(usuario.getPasswordHash().startsWith("$2a$"));
    }

    @Test @DisplayName("Autenticación con contraseña correcta → devuelve usuario")
    void autenticar_contrasenaCorrectaDevuelveUsuario() {
        usuarioService.registrar("Ana", "ana@test.com", "Segura123!");
        var autenticado = usuarioService.autenticar("ana@test.com", "Segura123!");
        assertEquals("ana@test.com", autenticado.getEmail());
    }

    @Test @DisplayName("Autenticación con contraseña incorrecta → Error: correo o contraseña incorrectos")
    void autenticar_contrasenaIncorrectaLanzaError() {
        usuarioService.registrar("Ana", "ana@test.com", "Segura123!");
        var ex = assertThrows(ErrorValidacion.class,
                () -> usuarioService.autenticar("ana@test.com", "incorrecta"));
        assertEquals("Correo o contraseña incorrectos.", ex.getMessage());
    }

    @Test @DisplayName("Autenticación con correo inexistente → Error: correo o contraseña incorrectos")
    void autenticar_correoInexistenteLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> usuarioService.autenticar("noexiste@test.com", "cualquiera"));
        assertEquals("Correo o contraseña incorrectos.", ex.getMessage());
    }

    @Test @DisplayName("Registro con correo duplicado → Error: ya existe esa cuenta")
    void registrar_correoDuplicadoLanzaError() {
        usuarioService.registrar("Ana", "ana@test.com", "Segura123!");
        var ex = assertThrows(ErrorValidacion.class,
                () -> usuarioService.registrar("Ana2", "ana@test.com", "Otra123!"));
        assertEquals("Ya existe una cuenta con ese correo electrónico.", ex.getMessage());
    }

    @Test @DisplayName("Registro con contraseña < 6 caracteres → Error: mínimo 6 caracteres")
    void registrar_contrasenaMenorDe6CaracteresLanzaError() {
        var ex = assertThrows(ErrorValidacion.class,
                () -> usuarioService.registrar("Ana", "ana@test.com", "123"));
        assertEquals("La contraseña debe tener al menos 6 caracteres.", ex.getMessage());
    }
}
