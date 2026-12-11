package com.techsupply.erp.reporteria.rest;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DashboardControllerTest {

    @Test
    void seleccionaRolConPrioridadDeterminista() {
        assertEquals("COMPRAS", DashboardController.elegirRolPrincipal(
                List.of("ROLE_ALMACEN", "ROLE_LOGISTICA", "ROLE_COMPRAS")));
        assertEquals("ADMIN", DashboardController.elegirRolPrincipal(
                List.of("ROLE_VENTAS", "ROLE_ADMIN")));
        assertEquals("CONTABILIDAD", DashboardController.elegirRolPrincipal(
                List.of("ROLE_CONTABILIDAD")));
    }

    @Test
    void rechazaUsuariosSinRolDeDashboard() {
        assertThrows(AccessDeniedException.class,
                () -> DashboardController.elegirRolPrincipal(List.of("ROLE_CLIENTE")));

        var authCliente = new UsernamePasswordAuthenticationToken(
                "cliente", "n/a", List.of(new SimpleGrantedAuthority("ROLE_CLIENTE")));
        assertThrows(AccessDeniedException.class,
                () -> DashboardController.resolverRolEfectivo("DIRECCION", authCliente));
        assertThrows(AccessDeniedException.class,
                () -> DashboardController.resolverRolEfectivo(null, null));
    }
}
