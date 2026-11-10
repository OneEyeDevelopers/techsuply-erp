package com.techsupply.erp.maestra.rest;

import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.maestra.api.AlmacenDto;
import com.techsupply.erp.maestra.api.AlmacenInputDto;
import com.techsupply.erp.maestra.negocio.AlmacenService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/almacenes")
public class AlmacenController {

    private final AlmacenService servicio;

    public AlmacenController(AlmacenService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ResultadoPaginado<AlmacenDto> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return servicio.listar(page, size);
    }

    @PostMapping
    public AlmacenDto crear(@Valid @RequestBody AlmacenInputDto dto) {
        return servicio.crear(dto);
    }

    @GetMapping("/{id}")
    public AlmacenDto obtener(@PathVariable Long id) {
        return servicio.obtenerPorId(id);
    }

    @PutMapping("/{id}")
    public AlmacenDto actualizar(@PathVariable Long id, @Valid @RequestBody AlmacenInputDto dto) {
        return servicio.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.bajaLogica(id);
        return ResponseEntity.noContent().build();
    }
}
