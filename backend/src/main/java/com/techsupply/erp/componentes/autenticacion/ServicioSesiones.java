package com.techsupply.erp.componentes.autenticacion;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioSesiones {

    private final UsuarioSesionPort usuarios;
    private final BCryptPasswordEncoder passwordEncoder;
    private final ProveedorJwt jwt;
    private final ServicioAuditoria auditoria;

    public ServicioSesiones(UsuarioSesionPort usuarios, BCryptPasswordEncoder passwordEncoder,
            ProveedorJwt jwt, ServicioAuditoria auditoria) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwt = jwt;
        this.auditoria = auditoria;
    }

    @Transactional
    public SesionAutenticada autenticar(String username, String password) {
        UsuarioSesionPort.UsuarioSesion usuario = usuarios.buscar(username)
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));
        Instant ahora = Instant.now();
        if (!usuario.activo() || usuario.bloqueado()) {
            throw new IllegalStateException("Usuario bloqueado o inactivo");
        }
        if (!passwordEncoder.matches(password, usuario.passwordHash())) {
            usuarios.registrarFallo(usuario);
            auditoria.registrar("usuarios", usuario.id(), null, null,
                    AccionAuditoria.LOGIN_FALLIDO);
            throw new IllegalArgumentException("Credenciales inválidas");
        }
        usuarios.registrarAcceso(usuario, ahora);
        auditoria.registrar("usuarios", usuario.id(), null, null,
                AccionAuditoria.LOGIN_EXITOSO);
        String refreshToken = UUID.randomUUID().toString();
        usuarios.guardarRefreshToken(usuario.username(), refreshToken);
        return new SesionAutenticada(crearAccessToken(usuario), refreshToken,
                jwt.getExpiresInSeconds());
    }

    @Transactional
    public SesionAutenticada refrescar(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("El refreshToken es obligatorio");
        }
        UsuarioSesionPort.UsuarioSesion usuario = usuarios.buscarPorRefreshToken(refreshToken)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token inválido"));
        if (!usuario.activo() || usuario.bloqueado()) {
            throw new IllegalStateException("Usuario bloqueado o inactivo");
        }
        usuarios.revocarRefreshToken(refreshToken);
        String nuevoRefreshToken = UUID.randomUUID().toString();
        usuarios.guardarRefreshToken(usuario.username(), nuevoRefreshToken);
        return new SesionAutenticada(crearAccessToken(usuario), nuevoRefreshToken,
                jwt.getExpiresInSeconds());
    }

    @Transactional
    public void cerrarSesion(String refreshToken) {
        usuarios.revocarRefreshToken(refreshToken);
    }

    private String crearAccessToken(UsuarioSesionPort.UsuarioSesion usuario) {
        return jwt.emitir(usuario.username(), Map.of(
                "roles", usuario.roles().stream()
                        .map(rol -> "ROLE_" + rol)
                        .reduce((a, b) -> a + "," + b)
                        .orElse(""),
                "permisos", usuario.permisos(),
                "uid", usuario.id()));
    }

    public record SesionAutenticada(
            String accessToken,
            String refreshToken,
            long expiresIn) {
    }
}
