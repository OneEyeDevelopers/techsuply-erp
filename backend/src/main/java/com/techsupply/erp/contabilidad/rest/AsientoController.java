package com.techsupply.erp.contabilidad.rest;

import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.contabilidad.api.AsientoDto;
import com.techsupply.erp.contabilidad.api.AsientoManualInputDto;
import com.techsupply.erp.contabilidad.api.ContraasientoInputDto;
import com.techsupply.erp.contabilidad.negocio.AsientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/contabilidad/asientos")
@Tag(name = "Asientos manuales y contraasientos",
        description = "Registro de asientos manuales y generación de contraasientos (RF-029.1)")
public class AsientoController {

    private final AsientoService asientoService;
    private final UsuarioActualService usuarioActual;

    public AsientoController(AsientoService asientoService, UsuarioActualService usuarioActual) {
        this.asientoService = asientoService;
        this.usuarioActual = usuarioActual;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','FINANZAS')")
    @Operation(summary = "Registrar asiento contable manual", description = "Exclusivo para Finanzas; valida partida doble y periodo abierto (RF-029.1)")
    public ResponseEntity<AsientoDto> registrarManual(@Valid @RequestBody AsientoManualInputDto input) {
        AsientoDto creado = asientoService.registrarAsientoManual(input, usuarioActual.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PostMapping("/{id}/contraasiento")
    @PreAuthorize("hasAnyRole('ADMIN','FINANZAS')")
    @Operation(summary = "Generar contraasiento", description = "Invierte cargos y abonos de un asiento existente en periodo abierto (CA-029.1-2)")
    public ResponseEntity<AsientoDto> contraasiento(@PathVariable Long id,
            @Valid @RequestBody(required = false) ContraasientoInputDto body) {
        String motivo = body == null ? null : body.motivo();
        AsientoDto reversa = asientoService.generarContraasiento(id, motivo, usuarioActual.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(reversa);
    }
}
