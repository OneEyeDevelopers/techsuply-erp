package com.techsupply.erp.maestra.rest;

import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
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

@RestController
@RequestMapping("/api/v1/proveedores")
public class ProveedorController {

    private final ProveedorService servicio;

    public ProveedorController(ProveedorService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ResultadoPaginado<ProveedorDto> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return servicio.listar(page, size);
    }

    @PostMapping
    public ProveedorDto crear(@Valid @RequestBody ProveedorInputDto dto) {
        return servicio.crear(dto);
    }

    @GetMapping("/{id}")
    public ProveedorDto obtener(@PathVariable Long id) {
        return servicio.obtenerPorId(id);
    }

    @PutMapping("/{id}")
    public ProveedorDto actualizar(@PathVariable Long id, @Valid @RequestBody ProveedorInputDto dto) {
        return servicio.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.bajaLogica(id);
        return ResponseEntity.noContent().build();
    }
}
