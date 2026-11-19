package com.techsupply.erp.maestra.rest;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.maestra.api.LineaProductoDto;
import com.techsupply.erp.maestra.api.LineaProductoInputDto;
import com.techsupply.erp.maestra.negocio.LineaProductoService;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/v1/lineas-producto")
@Tag(name = "Líneas de producto", description = "Clasificación jerárquica de productos")
public class LineaProductoController {

    private final LineaProductoService servicio;

    public LineaProductoController(LineaProductoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Buscar líneas", description = "Lista líneas con filtros y paginación")
    public ResultadoPaginado<LineaProductoDto> listar(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam Map<String, String> filtros) {
        Map<String, String> completos = new LinkedHashMap<>(filtros);
        completos.keySet().removeAll(Set.of("page", "size", "sort", "direction"));
        if (q != null && !q.isBlank()) {
            completos.put("q", q);
        }
        return servicio.buscar(new FiltroBusqueda(page, size,
                sort == null || sort.isBlank() ? "id" : sort,
                "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC,
                completos));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Crear línea")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Línea creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")})
    public LineaProductoDto crear(@Valid @RequestBody LineaProductoInputDto dto) {
        return servicio.crear(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar línea")
    public LineaProductoDto obtener(@PathVariable Long id) {
        return servicio.obtenerPorId(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Actualizar línea")
    public LineaProductoDto actualizar(@PathVariable Long id,
            @Valid @RequestBody LineaProductoInputDto dto) {
        return servicio.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Dar de baja línea")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
