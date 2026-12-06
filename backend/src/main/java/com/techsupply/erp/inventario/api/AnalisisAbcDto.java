package com.techsupply.erp.inventario.api;

import java.math.BigDecimal;

public record AnalisisAbcDto(
        Long productoId,
        String sku,
        String descripcion,
        BigDecimal valorConsumoAnual,
        BigDecimal porcentajeAcumulado,
        String clase) {
}
