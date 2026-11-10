package com.techsupply.erp.componentes.autenticacion;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UsuarioSesionPort {
    Optional<UsuarioSesion> buscar(String username);
    void registrarFallo(UsuarioSesion usuario);
    void registrarAcceso(UsuarioSesion usuario, Instant instante);

    record UsuarioSesion(String username, String passwordHash, boolean activo,
            boolean bloqueado, int intentosFallidos, List<String> roles) {
    }
}
