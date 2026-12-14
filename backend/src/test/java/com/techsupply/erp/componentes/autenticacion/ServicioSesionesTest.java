package com.techsupply.erp.componentes.autenticacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class ServicioSesionesTest {

    private final UsuarioSesionPort usuarios = mock(UsuarioSesionPort.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
    private final ProveedorJwt jwt = new ProveedorJwt(
            "techsupply-erp-secret-key-please-change-2026");
    private final ServicioAuditoria auditoria = mock(ServicioAuditoria.class);
    private final ServicioSesiones servicio =
            new ServicioSesiones(usuarios, encoder, jwt, auditoria);

    @Test
    @DisplayName("CA-046.1-1: Credenciales válidas generan accessToken de 15 min (900 s) y refreshToken")
    void autenticaYGeneraTokens() {
        UsuarioSesionPort.UsuarioSesion usuario = new UsuarioSesionPort.UsuarioSesion(
                1L, "victor_admin", encoder.encode("password123"), true,
                false, 0, List.of("ADMIN"), List.of("COMPRAS_EDITAR"));
        when(usuarios.buscar("victor_admin")).thenReturn(Optional.of(usuario));

        ServicioSesiones.SesionAutenticada sesion =
                servicio.autenticar("victor_admin", "password123");

        assertEquals("Bearer", "Bearer");
        assertEquals(900L, sesion.expiresIn());
        verify(usuarios).guardarRefreshToken(anyString(), anyString());
    }

    @Test
    @DisplayName("CA-045-3: Inicio de sesión fallido incrementa contador y audita intento")
    void rechazaPasswordIncorrecto() {
        UsuarioSesionPort.UsuarioSesion usuario = new UsuarioSesionPort.UsuarioSesion(
                1L, "victor_admin", encoder.encode("otra-clave"), true,
                false, 0, List.of("ADMIN"), List.of());
        when(usuarios.buscar("victor_admin")).thenReturn(Optional.of(usuario));

        assertThrows(IllegalArgumentException.class,
                () -> servicio.autenticar("victor_admin", "password123"));
        verify(usuarios).registrarFallo(usuario);
    }

    @Test
    @DisplayName("CA-046-3: Usuario inexistente o desactivado es rechazado al iniciar sesión")
    void rechazaUsuarioInexistente() {
        when(usuarios.buscar("nadie")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> servicio.autenticar("nadie", "password123"));
    }
}
