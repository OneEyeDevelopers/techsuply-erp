package com.techsupply.erp.ventas.api;

import java.math.BigDecimal;
import java.time.Instant;

public record RemisionContableDto(
        Long remisionId,
        String numero,
        Instant fecha,
        Long ordenVentaId,
        BigDecimal costoTotal) {
}
