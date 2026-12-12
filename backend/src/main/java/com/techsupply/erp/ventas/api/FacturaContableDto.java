package com.techsupply.erp.ventas.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FacturaContableDto(
        Long facturaId,
        String numero,
        LocalDate fecha,
        Long remisionId,
        BigDecimal base,
        BigDecimal iva,
        BigDecimal total) {
}
