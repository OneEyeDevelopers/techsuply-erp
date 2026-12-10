package com.techsupply.erp.reporteria.rest;

import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.reporteria.api.CatalogoReporteDto;
import com.techsupply.erp.reporteria.api.ReporteGeneradoDto;
import com.techsupply.erp.reporteria.negocio.ReportesExportablesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reporteria/reportes")
@Tag(name = "Reportes exportables",
        description = "Catálogo REP-01 a REP-16 con exportación a PDF y CSV (RF-040, RN-R05/R06)")
public class ReportesController {

    private final ReportesExportablesService reportesService;
    private final UsuarioActualService usuarioActual;

    public ReportesController(ReportesExportablesService reportesService,
            UsuarioActualService usuarioActual) {
        this.reportesService = reportesService;
        this.usuarioActual = usuarioActual;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar catálogo de reportes autorizados para el rol actual")
    public List<CatalogoReporteDto> catalogo(Authentication authentication) {
        return reportesService.listarCatalogo(extraerRoles(authentication));
    }

    @GetMapping("/{clave}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Consultar reporte estructurado por clave (REP-01 a REP-16)")
    public ReporteGeneradoDto consultar(
            @PathVariable String clave,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Authentication authentication) {
        return reportesService.generar(
                clave, desde, hasta, resolverIdentidad(authentication), extraerRoles(authentication));
    }

    @GetMapping("/{clave}/exportar")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Exportar reporte en PDF o CSV con fecha, parámetros, usuario y leyenda legal")
    public ResponseEntity<byte[]> exportar(
            @PathVariable String clave,
            @RequestParam(defaultValue = "PDF") String formato,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Authentication authentication) {
        String fmt = formato.trim().toUpperCase(Locale.ROOT);
        byte[] contenido = reportesService.exportar(
                clave, fmt, desde, hasta, resolverIdentidad(authentication), extraerRoles(authentication));

        boolean esPdf = "PDF".equals(fmt);
        MediaType mediaType = esPdf
                ? MediaType.APPLICATION_PDF
                : new MediaType("text", "csv", StandardCharsets.UTF_8);
        String extension = esPdf ? ".pdf" : ".csv";
        String nombreArchivo = clave.trim().toUpperCase(Locale.ROOT) + extension;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);
        headers.setContentDisposition(ContentDisposition.attachment().filename(nombreArchivo).build());
        return ResponseEntity.ok().headers(headers).body(contenido);
    }

    private static Set<String> extraerRoles(Authentication auth) {
        if (auth == null || auth.getAuthorities() == null) {
            return Set.of();
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    private String resolverIdentidad(Authentication auth) {
        Long uid = usuarioActual.id();
        String principal = (auth != null && auth.getName() != null && !auth.getName().isBlank())
                ? auth.getName()
                : "usuario";
        return principal + " (ID " + uid + ")";
    }
}
