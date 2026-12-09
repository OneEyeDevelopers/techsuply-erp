package com.techsupply.erp.ventas.rest;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.ventas.api.ConvertirCotizacionDto;
import com.techsupply.erp.ventas.api.CotizacionDto;
import com.techsupply.erp.ventas.api.CotizacionInputDto;
import com.techsupply.erp.ventas.api.OrdenVentaDto;
import com.techsupply.erp.ventas.negocio.CotizacionService;
import com.techsupply.erp.ventas.negocio.OrdenVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cotizaciones")
@Tag(name = "Cotizaciones", description = "Gestión de cotizaciones de venta")
public class CotizacionController {

    private final CotizacionService servicio;
    private final OrdenVentaService ordenVentaService;

    public CotizacionController(CotizacionService servicio, OrdenVentaService ordenVentaService) {
        this.servicio = servicio;
        this.ordenVentaService = ordenVentaService;
    }

    @GetMapping
    @Operation(summary = "Listar cotizaciones")
    public ResultadoPaginado<CotizacionDto> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        FiltroBusqueda filtro = new FiltroBusqueda(page, size,
                sort.isBlank() ? "id" : sort,
                "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC,
                Map.of());
        return servicio.listar(filtro);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','VENTAS')")
    @Operation(summary = "Crear cotización en borrador")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Cotización creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")})
    public CotizacionDto crear(@Valid @RequestBody CotizacionInputDto dto) {
        return servicio.crear(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar cotización por ID")
    public CotizacionDto obtener(@PathVariable Long id) {
        return servicio.obtenerPorId(id);
    }

    @PostMapping("/{id}/vigente")
    @PreAuthorize("hasAnyRole('ADMIN','VENTAS')")
    @Operation(summary = "Marcar cotización como vigente")
    public CotizacionDto hacerVigente(@PathVariable Long id) {
        return servicio.hacerVigente(id);
    }

    @PostMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('ADMIN','VENTAS')")
    @Operation(summary = "Cancelar cotización")
    public CotizacionDto cancelar(@PathVariable Long id) {
        return servicio.cancelar(id);
    }

    @PostMapping("/{id}/vencer")
    @PreAuthorize("hasAnyRole('ADMIN','VENTAS')")
    @Operation(summary = "Marcar cotización vigente como vencida")
    public CotizacionDto vencer(@PathVariable Long id) {
        return servicio.vencer(id);
    }

    @PostMapping("/{id}/convertir")
    @PreAuthorize("hasAnyRole('ADMIN','VENTAS')")
    @Operation(summary = "Convertir cotización vigente en orden de venta")
    public OrdenVentaDto convertir(@PathVariable Long id, @Valid @RequestBody ConvertirCotizacionDto dto) {
        return ordenVentaService.convertirDesdeCotizacion(id, dto);
    }
}
