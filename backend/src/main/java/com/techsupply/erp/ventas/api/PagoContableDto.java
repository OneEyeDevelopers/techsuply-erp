package com.techsupply.erp.ventas.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoContableDto(
        Long pagoId,
        Long facturaId,
        String facturaNumero,
        LocalDate fecha,
        BigDecimal monto) {
}
