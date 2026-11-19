package com.techsupply.erp.compras.rest;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.compras.api.OrdenCompraInputDto;
import com.techsupply.erp.compras.api.OrdenCompraRespuesta;
import com.techsupply.erp.compras.api.RecepcionInputDto;
import com.techsupply.erp.compras.api.RecepcionRespuesta;
import com.techsupply.erp.compras.negocio.OrdenCompraService;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/ordenes-compra")
@Tag(name = "Órdenes de compra", description = "Documentos de compra a proveedores")
public class OrdenCompraController {

    private final OrdenCompraService servicio;

    public OrdenCompraController(OrdenCompraService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Buscar órdenes", description = "Lista órdenes con filtros y paginación")
    public ResultadoPaginado<OrdenCompraRespuesta> listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Long proveedorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        Map<String, String> filtros = new LinkedHashMap<>();
        if (q != null && !q.isBlank()) {
            filtros.put("q", q);
        }
        FiltroBusqueda filtro = new FiltroBusqueda(page, size,
                sort == null || sort.isBlank() ? "fecha" : sort,
                "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC,
                filtros);
        return servicio.listar(filtro, estado, proveedorId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Crear orden manual", description = "Crea la orden en BORRADOR")
    public ResponseEntity<OrdenCompraRespuesta> crear(@Valid @RequestBody OrdenCompraInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(input));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar orden")
    public OrdenCompraRespuesta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Editar orden en borrador", description = "Solo admite órdenes en BORRADOR (RN-C05)")
    public OrdenCompraRespuesta actualizar(@PathVariable Long id,
            @Valid @RequestBody OrdenCompraInputDto input) {
        return servicio.actualizarBorrador(id, input);
    }

    @PostMapping("/{id}/emitir")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Emitir orden", description = "Pasa de BORRADOR a EMITIDA, registra precios y notifica al proveedor")
    public OrdenCompraRespuesta emitir(@PathVariable Long id) {
        return servicio.emitirComoRespuesta(id);
    }

    @PostMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Cancelar orden")
    public OrdenCompraRespuesta cancelar(@PathVariable Long id) {
        return servicio.cancelar(id);
    }

    @GetMapping("/{id}/pdf")
    @Operation(summary = "Descargar orden en PDF", description = "Documento interno sin validez fiscal (DA-09)")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        byte[] contenido = servicio.generarPdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"orden-compra-" + id + ".pdf\"")
                .body(contenido);
    }

    @PostMapping("/{id}/recepciones")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN')")
    @Operation(summary = "Registrar recepción",
            description = "Verifica cantidad, calidad y precio contra la orden (RF-010)")
    public ResponseEntity<RecepcionRespuesta> recibir(
            @PathVariable Long id, @Valid @RequestBody RecepcionInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.recibir(id, input));
    }

    @GetMapping("/{id}/recepciones")
    @Operation(summary = "Recepciones de la orden")
    public List<RecepcionRespuesta> listarRecepciones(@PathVariable Long id) {
        return servicio.listarRecepciones(id);
    }
}
