package com.techsupply.erp.contabilidad.rest;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.contabilidad.api.AsientoDto;
import com.techsupply.erp.contabilidad.api.BalancePruebaDto;
import com.techsupply.erp.contabilidad.api.MayorGeneralDto;
import com.techsupply.erp.contabilidad.negocio.ConsultaContableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/contabilidad")
@Tag(name = "Consultas contables", description = "Asientos, trazabilidad, mayor general y balance de prueba (RF-030, RF-031, RF-034)")
public class ContabilidadConsultaController {

    private final ConsultaContableService consultaService;

    public ContabilidadConsultaController(ConsultaContableService consultaService) {
        this.consultaService = consultaService;
    }

    @GetMapping("/asientos")
    @PreAuthorize("hasAnyRole('ADMIN','CONTABILIDAD','FINANZAS','DIRECCION','AUDITOR')")
    @Operation(summary = "Listar asientos contables", description = "Búsqueda paginada por periodo, documento origen o rango de fechas")
    public ResultadoPaginado<AsientoDto> listarAsientos(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) String origenTipo,
            @RequestParam(required = false) Long origenId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fecha") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        Map<String, String> filtros = new LinkedHashMap<>();
        if (q != null && !q.isBlank()) {
            filtros.put("q", q);
        }
        FiltroBusqueda filtro = new FiltroBusqueda(
                page,
                size,
                sort.isBlank() ? "fecha" : sort,
                "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC,
                filtros);
        return consultaService.listarAsientos(filtro, periodoId, origenTipo, origenId, desde, hasta);
    }

    @GetMapping("/asientos/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CONTABILIDAD','FINANZAS','DIRECCION','AUDITOR')")
    @Operation(summary = "Obtener asiento contable por identificador")
    public AsientoDto obtenerAsiento(@PathVariable Long id) {
        return consultaService.obtenerAsiento(id);
    }

    @GetMapping("/asientos/por-origen")
    @PreAuthorize("hasAnyRole('ADMIN','CONTABILIDAD','FINANZAS','DIRECCION','AUDITOR')")
    @Operation(summary = "Trazabilidad documento origen a asientos contables (RF-034)")
    public List<AsientoDto> rastrearPorDocumento(
            @RequestParam String origenTipo,
            @RequestParam Long origenId) {
        return consultaService.rastrearPorDocumento(origenTipo, origenId);
    }

    @GetMapping("/mayor-general")
    @PreAuthorize("hasAnyRole('ADMIN','CONTABILIDAD','FINANZAS','DIRECCION','AUDITOR')")
    @Operation(summary = "Consultar mayor general de una cuenta contable (RF-030)")
    public MayorGeneralDto mayorGeneral(
            @RequestParam Long cuentaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return consultaService.consultarMayorGeneral(cuentaId, desde, hasta);
    }

    @GetMapping("/balance-prueba")
    @PreAuthorize("hasAnyRole('ADMIN','CONTABILIDAD','FINANZAS','DIRECCION','AUDITOR')")
    @Operation(summary = "Consultar balance de prueba (RF-031)")
    public BalancePruebaDto balancePrueba(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return consultaService.consultarBalancePrueba(desde, hasta);
    }
}
