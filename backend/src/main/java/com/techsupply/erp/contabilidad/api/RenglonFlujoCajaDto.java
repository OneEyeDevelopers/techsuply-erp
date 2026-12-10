package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;

public record RenglonFlujoCajaDto(
        String concepto,
        String tipoFlujo,
        BigDecimal entradas,
        BigDecimal salidas,
        BigDecimal neto) {
}
