package com.techsupply.erp.ventas.rest;

import com.techsupply.erp.ventas.api.FacturaDto;
import com.techsupply.erp.ventas.api.PagoDto;
import com.techsupply.erp.ventas.api.RegistrarPagoInputDto;
import com.techsupply.erp.ventas.negocio.FacturaService;
import com.techsupply.erp.ventas.negocio.PagoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/facturas")
public class FacturaController {

    private final FacturaService facturaService;
    private final PagoService pagoService;

    public FacturaController(FacturaService facturaService, PagoService pagoService) {
        this.facturaService = facturaService;
        this.pagoService = pagoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANZAS', 'VENTAS', 'DIRECCION', 'AUDITOR')")
    public List<FacturaDto> listar() {
        return facturaService.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANZAS', 'VENTAS', 'DIRECCION', 'AUDITOR')")
    public FacturaDto obtener(@PathVariable Long id) {
        return facturaService.obtenerPorId(id);
    }

    @PostMapping("/desde-remision/{remisionId}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANZAS', 'VENTAS')")
    public FacturaDto emitirDesdeRemision(@PathVariable Long remisionId) {
        return facturaService.emitirDesdeRemision(remisionId);
    }

    @PostMapping("/{id}/pagos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANZAS')")
    public PagoDto registrarPago(@PathVariable Long id,
            @Valid @RequestBody RegistrarPagoInputDto entrada) {
        return pagoService.registrar(id, entrada.monto(), entrada.medio(), entrada.referencia());
    }
}
