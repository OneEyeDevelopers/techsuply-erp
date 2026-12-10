package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimientoMayorDto(
        Long asientoId,
        String asientoNumero,
        LocalDate fecha,
        String descripcion,
        String origenTipo,
        Long origenId,
        String origenNumero,
        BigDecimal debe,
        BigDecimal haber,
        BigDecimal saldoAcumulado) {
}
