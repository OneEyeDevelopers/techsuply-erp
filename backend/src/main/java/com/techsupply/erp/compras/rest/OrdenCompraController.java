package com.techsupply.erp.compras.rest;

import com.techsupply.erp.compras.negocio.OrdenCompraService;
import com.techsupply.erp.compras.api.OrdenCompraInputDto;
import com.techsupply.erp.compras.api.OrdenCompraRespuesta;
import com.techsupply.erp.compras.api.RecepcionInputDto;
import com.techsupply.erp.compras.api.RecepcionRespuesta;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ordenes-compra")
public class OrdenCompraController {

    private final OrdenCompraService servicio;

    public OrdenCompraController(OrdenCompraService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ResultadoPaginado<OrdenCompraRespuesta> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return servicio.listar(page, size);
    }

    @PostMapping
    public OrdenCompraRespuesta crear(@Valid @RequestBody OrdenCompraInputDto input) {
        return servicio.crear(input);
    }

    @GetMapping("/{id}")
    public OrdenCompraRespuesta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping("/{id}/emitir")
    public OrdenCompraRespuesta emitir(@PathVariable Long id) {
        return servicio.emitirComoRespuesta(id);
    }

    @PostMapping("/{id}/recepciones")
    public ResponseEntity<RecepcionRespuesta> recibir(
            @PathVariable Long id, @Valid @RequestBody RecepcionInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.recibir(id, input));
    }

    @GetMapping("/{id}/recepciones")
    public List<RecepcionRespuesta> listarRecepciones(@PathVariable Long id) {
        return servicio.listarRecepciones(id);
    }
}
