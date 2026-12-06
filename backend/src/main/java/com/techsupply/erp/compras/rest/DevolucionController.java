package com.techsupply.erp.compras.rest;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.compras.api.DevolucionInputDto;
import com.techsupply.erp.compras.api.DevolucionRespuesta;
import com.techsupply.erp.compras.negocio.DevolucionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Sort;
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
@RequestMapping("/api/v1/devoluciones")
@Tag(name = "Devoluciones a proveedor", description = "Devoluciones contra recepciones confirmadas")
public class DevolucionController {

    private final DevolucionService servicio;

    public DevolucionController(DevolucionService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar devoluciones", description = "Devoluciones a proveedor con paginación")
    public ResultadoPaginado<DevolucionRespuesta> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        FiltroBusqueda filtro = new FiltroBusqueda(page, size,
                sort == null || sort.isBlank() ? "fecha" : sort,
                "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC,
                new java.util.LinkedHashMap<>());
        return servicio.listar(filtro);
    }

    @GetMapping("/recepciones/{recepcionId}")
    @Operation(summary = "Devoluciones de una recepción")
    public List<DevolucionRespuesta> porRecepcion(@PathVariable Long recepcionId) {
        return servicio.listarPorRecepcion(recepcionId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS','ALMACEN')")
    @Operation(summary = "Registrar devolución a proveedor",
            description = "Genera la salida de inventario con motivo DEVOLUCION_COMPRA (RN-C08)")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Devolución registrada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")})
    public DevolucionRespuesta crear(@Valid @RequestBody DevolucionInputDto input) {
        return servicio.crear(input);
    }
}
