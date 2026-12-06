package com.techsupply.erp.compras.rest;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.compras.api.OrdenCompraRespuesta;
import com.techsupply.erp.compras.api.RechazoRequisicionDto;
import com.techsupply.erp.compras.api.RequisicionInputDto;
import com.techsupply.erp.compras.api.RequisicionRespuesta;
import com.techsupply.erp.compras.negocio.OrdenCompraMapper;
import com.techsupply.erp.compras.negocio.OrdenCompraService;
import com.techsupply.erp.compras.negocio.RequisicionService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/requisiciones")
@Tag(name = "Requisiciones", description = "Solicitudes de compra, automáticas o manuales")
public class RequisicionController {

    private final RequisicionService servicio;
    private final OrdenCompraService ordenesCompra;
    private final OrdenCompraMapper ordenCompraMapper;

    public RequisicionController(RequisicionService servicio,
            OrdenCompraService ordenesCompra, OrdenCompraMapper ordenCompraMapper) {
        this.servicio = servicio;
        this.ordenesCompra = ordenesCompra;
        this.ordenCompraMapper = ordenCompraMapper;
    }

    @GetMapping
    @Operation(summary = "Buscar requisiciones", description = "Lista requisiciones con filtros y paginación")
    public ResultadoPaginado<RequisicionRespuesta> listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        Map<String, String> filtros = new java.util.LinkedHashMap<>();
        if (q != null && !q.isBlank()) {
            filtros.put("q", q);
        }
        FiltroBusqueda filtro = new FiltroBusqueda(page, size,
                sort == null || sort.isBlank() ? "fecha" : sort,
                "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC,
                filtros);
        return servicio.listar(filtro, estado);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN')")
    @Operation(summary = "Crear requisición manual")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Requisición creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")})
    public RequisicionRespuesta crear(@Valid @RequestBody RequisicionInputDto input) {
        return servicio.crear(input);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar requisición")
    public RequisicionRespuesta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping("/{id}/aprobar")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Aprobar requisición", description = "La aprueba el gerente de compras (RF-008.1)")
    public RequisicionRespuesta aprobar(@PathVariable Long id) {
        return servicio.aprobar(id);
    }

    @PostMapping("/{id}/rechazar")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Rechazar requisición", description = "Requiere motivo (RF-008.1)")
    public RequisicionRespuesta rechazar(@PathVariable Long id,
            @Valid @RequestBody RechazoRequisicionDto rechazo) {
        return servicio.rechazar(id, rechazo.motivo());
    }

    @PostMapping("/{id}/orden")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Convertir en orden de compra",
            description = "Genera una OC en borrador con el proveedor principal y el precio vigente")
    public ResponseEntity<OrdenCompraRespuesta> convertirEnOrden(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ordenCompraMapper.aRespuesta(ordenesCompra.crearDesdeRequisicion(id)));
    }
}
