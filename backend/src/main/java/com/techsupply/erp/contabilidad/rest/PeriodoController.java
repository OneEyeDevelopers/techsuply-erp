package com.techsupply.erp.contabilidad.rest;

import com.techsupply.erp.contabilidad.api.PeriodoContableDto;
import com.techsupply.erp.contabilidad.api.ReabrirPeriodoDto;
import com.techsupply.erp.contabilidad.negocio.PeriodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/contabilidad/periodos")
@Tag(name = "Periodos contables", description = "Cierre y reapertura de periodos contables (RF-029.2)")
public class PeriodoController {

    private final PeriodoService periodoService;

    public PeriodoController(PeriodoService periodoService) {
        this.periodoService = periodoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CONTABILIDAD','FINANZAS','DIRECCION','AUDITOR')")
    @Operation(summary = "Listar periodos contables")
    public List<PeriodoContableDto> listar() {
        return periodoService.listar();
    }

    @PostMapping("/{id}/cerrar")
    @PreAuthorize("hasAnyRole('ADMIN','FINANZAS')")
    @Operation(summary = "Cerrar periodo contable", description = "Cierra un periodo abierto y publica PeriodoCerrado")
    public PeriodoContableDto cerrar(@PathVariable Long id) {
        return periodoService.cerrar(id);
    }

    @PostMapping("/{id}/reabrir")
    @PreAuthorize("hasAnyRole('ADMIN','DIRECCION')")
    @Operation(summary = "Reabrir periodo contable", description = "Reabre un periodo cerrado registrando motivo en auditoría")
    public PeriodoContableDto reabrir(@PathVariable Long id,
            @Valid @RequestBody ReabrirPeriodoDto body) {
        return periodoService.reabrir(id, body.motivo());
    }
}
