package com.techsupply.erp.reporteria.api;

import java.math.BigDecimal;

public record KpiDashboardDto(
        String clave,
        String etiqueta,
        BigDecimal valor,
        String unidad,
        String categoria) {

    public static KpiDashboardDto moneda(String clave, String etiqueta, BigDecimal valor, String categoria) {
        return new KpiDashboardDto(clave, etiqueta, valor == null ? BigDecimal.ZERO : valor, "MXN", categoria);
    }

    public static KpiDashboardDto conteo(String clave, String etiqueta, long valor, String categoria) {
        return new KpiDashboardDto(clave, etiqueta, BigDecimal.valueOf(valor), "UNIDADES", categoria);
    }
}
