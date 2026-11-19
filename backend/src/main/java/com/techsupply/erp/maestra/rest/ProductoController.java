package com.techsupply.erp.maestra.rest;

import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.maestra.api.ProductoDto;
import com.techsupply.erp.maestra.api.ProductoInputDto;
import com.techsupply.erp.maestra.negocio.ProductoService;
import jakarta.validation.Valid;
import java.lang.Long;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Sort;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Catálogo de productos")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Buscar productos", description = "Lista productos con filtros, búsqueda de texto y paginación")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")})
    public ResultadoPaginado<ProductoDto> listar(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam Map<String, String> filtros) {
        Map<String, String> filtrosCompletos = new LinkedHashMap<>(filtros);
        filtrosCompletos.keySet().removeAll(Set.of("page", "size", "sort", "direction"));
        if (q != null && !q.isBlank()) {
            filtrosCompletos.put("q", q);
        }
        FiltroBusqueda filtro = new FiltroBusqueda(page, size,
                sort == null || sort.isBlank() ? "id" : sort,
                "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC,
                filtrosCompletos);
        return servicio.buscar(filtro);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Crear producto")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Producto creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "409", description = "Conflicto de datos")})
    public ProductoDto crear(@Valid @RequestBody ProductoInputDto dto) {
        return servicio.crear(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar producto")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")})
    public ProductoDto obtener(@PathVariable Long id) {
        return servicio.obtenerPorId(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Actualizar producto")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflicto de datos")})
    public ProductoDto actualizar(@PathVariable Long id, @Valid @RequestBody ProductoInputDto dto) {
        return servicio.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COMPRAS')")
    @Operation(summary = "Dar de baja producto")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Producto dado de baja"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado")})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
