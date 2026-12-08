package com.techsupply.erp.ventas.api;

import java.math.BigDecimal;

public record DetalleRemisionDto(
        Long id,
        Long detalleOvId,
        Long productoId,
        int cantidad,
        BigDecimal costoUnitario) {
}
