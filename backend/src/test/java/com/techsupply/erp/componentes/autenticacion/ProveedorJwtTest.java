package com.techsupply.erp.componentes.autenticacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.jsonwebtoken.Claims;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ProveedorJwtTest {

    private final ProveedorJwt proveedor = new ProveedorJwt(
            "techsupply-erp-secret-key-please-change-2026");

    @Test
    void generaYValidaJwt() {
        String token = proveedor.emitir("victor_admin",
                Map.of("roles", "ROLE_ADMIN", "permisos", java.util.List.of("COMPRAS_EDITAR")));

        Claims claims = proveedor.validar(token);

        assertEquals("victor_admin", claims.getSubject());
        assertEquals("ROLE_ADMIN", claims.get("roles", String.class));
        assertEquals(900L, proveedor.getExpiresInSeconds());
    }

    @Test
    void rechazaTokenInvalido() {
        assertThrows(RuntimeException.class, () -> proveedor.validar("token.invalido"));
    }

    @Test
    void rechazaSecretoCorto() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProveedorJwt("corta"));
    }
}
