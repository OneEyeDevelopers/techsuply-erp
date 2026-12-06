package com.techsupply.erp.inventario.api;

import java.math.BigDecimal;

public record RotacionDto(Long productoId, String sku, String descripcion,
        BigDecimal costoVentas, BigDecimal inventarioPromedio,
        BigDecimal rotacion, BigDecimal diasInventario) {
}
