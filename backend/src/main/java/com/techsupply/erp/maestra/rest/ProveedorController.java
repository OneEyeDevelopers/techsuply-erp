package com.techsupply.erp.maestra.rest;

import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.maestra.api.ProveedorDto;
import com.techsupply.erp.maestra.api.ProveedorInputDto;
import com.techsupply.erp.maestra.negocio.ProveedorService;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/proveedores")
@Tag(name = "Proveedores", description = "Catálogo de proveedores")
public class ProveedorController {

    private final ProveedorService servicio;

    public ProveedorController(ProveedorService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Buscar proveedores", description = "Lista proveedores con filtros y paginación")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Listado obtenido"),
            @ApiResponse(responseCode = "400", description = "Parámetros inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")})
    public ResultadoPaginado<ProveedorDto> listar(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam Map<String, String> filtros) {
        Map<String, String> filtrosCompletos = new LinkedHashMap<>(filtros);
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
    @Operation(summary = "Crear proveedor")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Proveedor creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "409", description = "Proveedor duplicado")})
    public ProveedorDto crear(@Valid @RequestBody ProveedorInputDto dto) {
        return servicio.crear(dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar proveedor")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Proveedor encontrado"),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado")})
    public ProveedorDto obtener(@PathVariable Long id) {
        return servicio.obtenerPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar proveedor")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Proveedor actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflicto de datos")})
    public ProveedorDto actualizar(@PathVariable Long id, @Valid @RequestBody ProveedorInputDto dto) {
        return servicio.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Dar de baja proveedor")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Proveedor dado de baja"),
            @ApiResponse(responseCode = "404", description = "Proveedor no encontrado")})
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
