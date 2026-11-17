package com.techsupply.erp.maestra.api;

import java.math.BigDecimal;

public record ProductoDto(
        Long id,
        String sku,
        String descripcion,
        String unidadMedida,
        BigDecimal precio,
        BigDecimal tasaIva,
        Long lineaProductoId,
        boolean activo) {
}
