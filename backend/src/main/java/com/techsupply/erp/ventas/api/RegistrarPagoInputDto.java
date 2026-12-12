package com.techsupply.erp.ventas.api;

import com.techsupply.erp.ventas.dominio.MedioPago;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record RegistrarPagoInputDto(
        @NotNull @Positive BigDecimal monto,
        @NotNull MedioPago medio,
        String referencia) {
}
