package com.techsupply.erp.ventas.rest;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.ventas.api.OrdenVentaDto;
import com.techsupply.erp.ventas.api.RemisionDto;
import com.techsupply.erp.ventas.negocio.OrdenVentaService;
import com.techsupply.erp.ventas.negocio.RemisionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ordenes-venta")
@Tag(name = "Órdenes de Venta", description = "Gestión y confirmación de órdenes de venta")
public class OrdenVentaController {

    private final OrdenVentaService servicio;
    private final RemisionService remisionService;

    public OrdenVentaController(OrdenVentaService servicio, RemisionService remisionService) {
        this.servicio = servicio;
        this.remisionService = remisionService;
    }

    @GetMapping
    @Operation(summary = "Listar órdenes de venta")
    public ResultadoPaginado<OrdenVentaDto> listar(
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

    @GetMapping("/{id}")
    @Operation(summary = "Consultar orden de venta por ID")
    public OrdenVentaDto obtener(@PathVariable Long id) {
        return servicio.obtenerPorId(id);
    }

    @PostMapping("/{id}/confirmar")
    @PreAuthorize("hasAnyRole('ADMIN','VENTAS')")
    @Operation(summary = "Confirmar orden de venta (valida crédito, reserva stock y publica evento)")
    public OrdenVentaDto confirmar(@PathVariable Long id) {
        return servicio.confirmar(id);
    }

    @PostMapping("/{id}/remitir")
    @PreAuthorize("hasAnyRole('ADMIN','VENTAS','ALMACEN')")
    @Operation(summary = "Emitir remisión, registrar salida de stock y marcar orden como REMITIDA")
    public RemisionDto remitir(@PathVariable Long id) {
        return remisionService.emitirDesdeOrden(id);
    }
}
