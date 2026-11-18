package com.techsupply.erp.compras.rest;

import com.techsupply.erp.compras.negocio.OrdenCompraService;
import com.techsupply.erp.compras.api.OrdenCompraInputDto;
import com.techsupply.erp.compras.api.OrdenCompraRespuesta;
import com.techsupply.erp.compras.api.RecepcionInputDto;
import com.techsupply.erp.compras.api.RecepcionRespuesta;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/ordenes-compra")
@Tag(name = "Órdenes de compra", description = "Gestión de compras y recepciones")
public class OrdenCompraController {

    private final OrdenCompraService servicio;

    public OrdenCompraController(OrdenCompraService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar órdenes de compra")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")})
    public ResultadoPaginado<OrdenCompraRespuesta> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return servicio.listar(page, size);
    }

    @PostMapping
    @Operation(summary = "Crear orden de compra")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Orden creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Proveedor o producto no encontrado"),
            @ApiResponse(responseCode = "409", description = "No se puede crear la orden")})
    public OrdenCompraRespuesta crear(@Valid @RequestBody OrdenCompraInputDto input) {
        return servicio.crear(input);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar orden de compra")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Orden encontrada"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")})
    public OrdenCompraRespuesta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping("/{id}/emitir")
    @Operation(summary = "Emitir orden de compra")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Orden emitida"),
            @ApiResponse(responseCode = "400", description = "Estado inválido"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada"),
            @ApiResponse(responseCode = "409", description = "La orden no puede emitirse")})
    public OrdenCompraRespuesta emitir(@PathVariable Long id) {
        return servicio.emitirComoRespuesta(id);
    }

    @PostMapping("/{id}/recepciones")
    @Operation(summary = "Registrar recepción", description = "Registra una recepción y actualiza el inventario")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Recepción registrada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Orden, almacén o detalle no encontrado"),
            @ApiResponse(responseCode = "409", description = "Recepción no permitida")})
    public ResponseEntity<RecepcionRespuesta> recibir(
            @PathVariable Long id, @Valid @RequestBody RecepcionInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.recibir(id, input));
    }

    @GetMapping("/{id}/recepciones")
    @Operation(summary = "Listar recepciones de una orden")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Recepciones obtenidas"),
            @ApiResponse(responseCode = "404", description = "Orden no encontrada")})
    public List<RecepcionRespuesta> listarRecepciones(@PathVariable Long id) {
        return servicio.listarRecepciones(id);
    }
}
