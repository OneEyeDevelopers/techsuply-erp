package com.techsupply.erp.compras.rest;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.compras.api.RecepcionRespuesta;
import com.techsupply.erp.compras.negocio.OrdenCompraService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/recepciones")
@Tag(name = "Recepciones", description = "Recepción de bienes contra órdenes de compra")
public class RecepcionController {

    private final OrdenCompraService servicio;

    public RecepcionController(OrdenCompraService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Buscar recepciones", description = "Lista recepciones con filtros y paginación")
    public ResultadoPaginado<RecepcionRespuesta> listar(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        Map<String, String> filtros = new LinkedHashMap<>();
        if (q != null && !q.isBlank()) {
            filtros.put("q", q);
        }
        return servicio.listarRecepciones(new FiltroBusqueda(page, size,
                sort == null || sort.isBlank() ? "fecha" : sort,
                "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC,
                filtros));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar recepción")
    public RecepcionRespuesta obtener(@PathVariable Long id) {
        return servicio.obtenerRecepcion(id);
    }

    @PostMapping("/{id}/autorizar")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Autorizar recepción",
            description = "Autoriza la diferencia de precio de una recepción en revisión (RN-C07, RN-S11)")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Recepción confirmada"),
            @ApiResponse(responseCode = "400", description = "No requiere autorización"),
            @ApiResponse(responseCode = "404", description = "Recepción no encontrada")})
    public RecepcionRespuesta autorizar(@PathVariable Long id) {
        return servicio.autorizarRecepcion(id);
    }
}
