package com.techsupply.erp.contabilidad.rest;

import com.techsupply.erp.contabilidad.api.CuentaContableDto;
import com.techsupply.erp.contabilidad.api.CuentaContableInputDto;
import com.techsupply.erp.contabilidad.negocio.CuentaContableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/contabilidad/cuentas")
@Tag(name = "Plan de cuentas", description = "Catálogo de cuentas contables con alta y baja lógica (RF-028)")
public class CuentaContableController {

    private final CuentaContableService cuentaService;

    public CuentaContableController(CuentaContableService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CONTABILIDAD','FINANZAS','DIRECCION','AUDITOR')")
    @Operation(summary = "Listar plan de cuentas")
    public List<CuentaContableDto> listar(
            @RequestParam(defaultValue = "false") boolean soloActivas) {
        return cuentaService.listar(soloActivas);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CONTABILIDAD','FINANZAS')")
    @Operation(summary = "Dar de alta cuenta contable")
    public ResponseEntity<CuentaContableDto> crear(@Valid @RequestBody CuentaContableInputDto input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cuentaService.crear(input));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CONTABILIDAD','FINANZAS')")
    @Operation(summary = "Dar de baja lógica una cuenta contable")
    public CuentaContableDto desactivar(@PathVariable Long id) {
        return cuentaService.desactivar(id);
    }
}
