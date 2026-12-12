package com.techsupply.erp.reporteria.rest;

import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.reporteria.api.DashboardRolDto;
import com.techsupply.erp.reporteria.negocio.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reporteria/dashboard")
@Tag(name = "Dashboards por rol", description = "Indicadores ejecutivos y operativos por rol con caché de 60 s (RF-039)")
public class DashboardController {

    private static final List<String> PRIORIDAD_ROLES = List.of(
            "DIRECCION", "ADMIN", "FINANZAS", "CONTABILIDAD", "VENTAS", "COMPRAS",
            "LOGISTICA", "ALMACEN", "INVENTARIO", "RRHH", "AUDITOR");

    private final DashboardService dashboardService;
    private final UsuarioActualService usuarioActual;

    public DashboardController(DashboardService dashboardService, UsuarioActualService usuarioActual) {
        this.dashboardService = dashboardService;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Consultar dashboard por rol",
            description = "Devuelve los KPIs correspondientes al rol del usuario autenticado (o rol filtrado para ADMIN/DIRECCION) con caché de 60 segundos")
    public DashboardRolDto consultar(
            @RequestParam(required = false) String rol,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Authentication authentication) {
        usuarioActual.id();
        String rolEfectivo = resolverRolEfectivo(rol, authentication);
        return dashboardService.consultarPorRol(rolEfectivo, desde, hasta);
    }

    static String resolverRolEfectivo(String rolSolicitado, Authentication auth) {
        if (auth == null) {
            throw new AccessDeniedException("Sin dashboard para este rol");
        }
        List<String> autoridades = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        boolean esDireccionOAdmin = autoridades.stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a) || "ROLE_DIRECCION".equals(a));
        if (esDireccionOAdmin && rolSolicitado != null && !rolSolicitado.isBlank()) {
            return rolSolicitado;
        }
        return elegirRolPrincipal(autoridades);
    }

    static String elegirRolPrincipal(Collection<String> autoridades) {
        return autoridades.stream()
                .map(a -> a.replaceFirst("^ROLE_", ""))
                .filter(PRIORIDAD_ROLES::contains)
                .min(Comparator.comparingInt(PRIORIDAD_ROLES::indexOf))
                .orElseThrow(() -> new AccessDeniedException("Sin dashboard para este rol"));
    }
}
