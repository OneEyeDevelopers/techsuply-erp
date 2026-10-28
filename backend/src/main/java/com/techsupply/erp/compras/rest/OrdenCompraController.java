package com.techsupply.erp.compras.rest;

import com.techsupply.erp.compras.api.ComprasApi;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/compras/ordenes-compra")
public class OrdenCompraController {

    private final ComprasApi comprasApi;
    private final OrdenCompraMapper mapper;

    public OrdenCompraController(ComprasApi comprasApi, OrdenCompraMapper mapper) {
        this.comprasApi = comprasApi;
        this.mapper = mapper;
    }

    @PostMapping
    public OrdenCompraRespuesta crear(@Valid @RequestBody OrdenCompraSolicitud solicitud) {
        return mapper.aRespuesta(comprasApi.crearDesdeRequisicion(solicitud.requisicionId()));
    }

    @PostMapping("/{id}/emitir")
    public OrdenCompraRespuesta emitir(@PathVariable Long id) {
        return mapper.aRespuesta(comprasApi.emitir(id));
    }
}
