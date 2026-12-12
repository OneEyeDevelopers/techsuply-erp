package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BalancePruebaDto(
        LocalDate desde,
        LocalDate hasta,
        List<RenglonBalancePruebaDto> cuentas,
        BigDecimal totalInicialDeudor,
        BigDecimal totalInicialAcreedor,
        BigDecimal totalMovimientosDebe,
        BigDecimal totalMovimientosHaber,
        BigDecimal totalFinalDeudor,
        BigDecimal totalFinalAcreedor,
        boolean cuadrado) {
}
