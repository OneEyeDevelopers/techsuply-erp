package com.techsupply.erp.ventas.api;

import java.math.BigDecimal;

public record DetalleCotizacionDto(
        Long id,
        Long productoId,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal descuentoPct,
        BigDecimal tasaIva,
        BigDecimal subtotal,
        BigDecimal importeIva) {
}
