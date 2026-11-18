package com.techsupply.erp.componentes.autenticacion;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UsuarioSesionPort {
    Optional<UsuarioSesion> buscar(String username);
    void registrarFallo(UsuarioSesion usuario);
    void registrarAcceso(UsuarioSesion usuario, Instant instante);
    void guardarRefreshToken(String username, String refreshToken);
    Optional<UsuarioSesion> buscarPorRefreshToken(String refreshToken);
    void revocarRefreshToken(String refreshToken);

    record UsuarioSesion(Long id, String username, String passwordHash, boolean activo,
            boolean bloqueado, int intentosFallidos, List<String> roles,
            List<String> permisos) {
    }
}
