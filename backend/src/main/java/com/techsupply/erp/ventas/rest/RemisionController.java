package com.techsupply.erp.ventas.rest;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.ventas.api.RemisionDto;
import com.techsupply.erp.ventas.negocio.RemisionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/remisiones")
@Tag(name = "Remisiones", description = "Consulta de remisiones de venta")
public class RemisionController {

    private final RemisionService servicio;

    public RemisionController(RemisionService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar remisiones")
    public ResultadoPaginado<RemisionDto> listar(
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
    @Operation(summary = "Consultar remisión por ID")
    public RemisionDto obtener(@PathVariable Long id) {
        return servicio.obtenerPorId(id);
    }
}
