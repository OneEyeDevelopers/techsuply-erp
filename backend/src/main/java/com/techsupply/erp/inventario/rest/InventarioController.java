package com.techsupply.erp.inventario.rest;

import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.inventario.api.*;
import com.techsupply.erp.inventario.negocio.InventarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/inventario")
@Tag(name = "Inventario", description = "Existencias, kardex, ajustes, conteos y alertas")
public class InventarioController {

    private final InventarioService servicio;

    public InventarioController(InventarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/resumen")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','LOGISTICA','VENTAS','DIRECCION','AUDITOR','FINANZAS')")
    @Operation(summary = "Indicadores generales de inventario")
    public ResumenInventarioDto resumen() {
        return servicio.resumen();
    }

    @GetMapping("/existencias")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','LOGISTICA','VENTAS','DIRECCION','AUDITOR','FINANZAS')")
    @Operation(summary = "Consultar existencias", description = "Existencia física, reservada y disponible por producto/almacén")
    public ResultadoPaginado<ExistenciaDto> existencias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long productoId,
            @RequestParam(required = false) Long almacenId,
            @RequestParam(required = false) Boolean stockBajo) {
        return servicio.listarExistencias(page, size, q, productoId, almacenId, stockBajo);
    }

    @GetMapping("/productos/{productoId}/kardex")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','LOGISTICA','VENTAS','DIRECCION','AUDITOR','FINANZAS')")
    @Operation(summary = "Consultar kardex", description = "Movimientos cronológicos con saldo posterior por almacén")
    public List<MovimientoDto> kardex(@PathVariable Long productoId,
            @RequestParam(required = false) Long almacenId) {
        return servicio.kardex(productoId, almacenId);
    }

    @GetMapping("/movimientos")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','LOGISTICA','VENTAS','DIRECCION','AUDITOR','FINANZAS')")
    @Operation(summary = "Buscar movimientos", description = "El kardex es de solo lectura: los movimientos son inmutables")
    public ResultadoPaginado<MovimientoDto> movimientos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long productoId,
            @RequestParam(required = false) Long almacenId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String motivo) {
        return servicio.listarMovimientos(page, size, q, productoId, almacenId, tipo, motivo);
    }

    @GetMapping("/ajustes")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','LOGISTICA','DIRECCION','FINANZAS','AUDITOR')")
    @Operation(summary = "Buscar ajustes de inventario")
    public ResultadoPaginado<AjusteDto> ajustes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String estado) {
        return servicio.listarAjustes(page, size, estado);
    }

    @PostMapping("/ajustes")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN','LOGISTICA','COMPRAS')")
    @Operation(summary = "Solicitar ajuste", description = "Motivo obligatorio; ajustes sobre el umbral quedan pendientes")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Ajuste registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "409", description = "Existencia insuficiente")})
    public ResponseEntity<AjusteDto> crearAjuste(@Valid @RequestBody AjusteInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearAjuste(input));
    }

    @PostMapping("/ajustes/{id}/aprobar")
    @PreAuthorize("hasAnyRole('ADMIN','DIRECCION','FINANZAS','COMPRAS')")
    @Operation(summary = "Aprobar ajuste", description = "La persona solicitante no puede aprobar su propio ajuste")
    public AjusteDto aprobarAjuste(@PathVariable Long id) {
        return servicio.aprobarAjuste(id);
    }

    @PostMapping("/ajustes/{id}/rechazar")
    @PreAuthorize("hasAnyRole('ADMIN','DIRECCION','FINANZAS','COMPRAS')")
    @Operation(summary = "Rechazar ajuste")
    public AjusteDto rechazarAjuste(@PathVariable Long id,
            @Valid @RequestBody RechazoAjusteDto input) {
        return servicio.rechazarAjuste(id, input.motivo());
    }

    @GetMapping("/alertas")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','LOGISTICA','DIRECCION','AUDITOR')")
    @Operation(summary = "Consultar alertas de inventario")
    public ResultadoPaginado<AlertaDto> alertas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String estado) {
        return servicio.listarAlertas(page, size, estado);
    }

    @PostMapping("/alertas/{id}/resolver")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','LOGISTICA')")
    @Operation(summary = "Resolver alerta")
    public AlertaDto resolverAlerta(@PathVariable Long id) {
        return servicio.resolverAlerta(id);
    }

    @GetMapping("/conteos")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','LOGISTICA','DIRECCION','AUDITOR')")
    @Operation(summary = "Buscar conteos cíclicos")
    public ResultadoPaginado<ConteoDto> conteos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String estado) {
        return servicio.listarConteos(page, size, estado);
    }

    @PostMapping("/conteos")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN','LOGISTICA')")
    @Operation(summary = "Programar conteo cíclico")
    public ResponseEntity<ConteoDto> crearConteo(@Valid @RequestBody ConteoInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearConteo(input));
    }

    @PostMapping("/conteos/{id}/captura")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN','LOGISTICA')")
    @Operation(summary = "Capturar conteo", description = "Compara cantidades físicas contra el snapshot del sistema")
    public ConteoDto capturarConteo(@PathVariable Long id,
            @Valid @RequestBody ConteoCapturaDto input) {
        return servicio.capturarConteo(id, input);
    }

    @PostMapping("/conteos/{id}/cerrar")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN','LOGISTICA')")
    @Operation(summary = "Cerrar conteo", description = "Genera ajustes pendientes para las diferencias")
    public ConteoDto cerrarConteo(@PathVariable Long id) {
        return servicio.cerrarConteo(id);
    }

    @GetMapping("/analisis-abc")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','DIRECCION','FINANZAS','AUDITOR')")
    @Operation(summary = "Análisis ABC", description = "Clasificación por valor de consumo anual, grupos 80/15/5")
    public List<AnalisisAbcDto> analisisAbc() {
        return servicio.analisisAbc();
    }

    @GetMapping("/rotacion")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','DIRECCION','FINANZAS','AUDITOR')")
    @Operation(summary = "Rotación de inventario", description = "Costo de ventas / inventario actual")
    public List<RotacionDto> rotacion() {
        return servicio.rotacion();
    }

    @GetMapping("/productos/{productoId}/etiqueta")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN','LOGISTICA')")
    @Operation(summary = "Generar etiqueta de producto Code128")
    public ResponseEntity<byte[]> etiqueta(@PathVariable Long productoId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"etiqueta-producto-" + productoId + ".pdf\"")
                .body(servicio.generarEtiqueta(productoId));
    }
}
