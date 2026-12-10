package com.techsupply.erp.reporteria.rest;

import com.techsupply.erp.reporteria.api.MargenOperativoDto;
import com.techsupply.erp.reporteria.api.RentabilidadClienteDto;
import com.techsupply.erp.reporteria.api.ResumenAbcReporteDto;
import com.techsupply.erp.reporteria.negocio.AnalisisFinancieroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reporteria/analisis")
@Tag(name = "Análisis financiero y ABC",
        description = "Rentabilidad por cliente, margen operativo y análisis ABC reutilizando Inventario (RF-041 a RF-043)")
public class AnalisisFinancieroController {

    private final AnalisisFinancieroService analisisService;

    public AnalisisFinancieroController(AnalisisFinancieroService analisisService) {
        this.analisisService = analisisService;
    }

    @GetMapping("/rentabilidad-clientes")
    @PreAuthorize("hasAnyRole('ADMIN','DIRECCION','FINANZAS','VENTAS','AUDITOR')")
    @Operation(summary = "Rentabilidad por cliente (RF-041)")
    public List<RentabilidadClienteDto> rentabilidadClientes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return analisisService.rentabilidadPorCliente(desde, hasta);
    }

    @GetMapping("/margen-operativo")
    @PreAuthorize("hasAnyRole('ADMIN','DIRECCION','FINANZAS','AUDITOR')")
    @Operation(summary = "Margen operativo del periodo (RF-042)")
    public MargenOperativoDto margenOperativo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return analisisService.margenOperativo(desde, hasta);
    }

    @GetMapping("/abc")
    @PreAuthorize("hasAnyRole('ADMIN','DIRECCION','FINANZAS','ALMACEN','COMPRAS','AUDITOR')")
    @Operation(summary = "Análisis ABC de inventario reutilizado en reportería (RF-043)")
    public ResumenAbcReporteDto analisisAbc() {
        return analisisService.reporteAbc();
    }
}
