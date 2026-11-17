package com.techsupply.erp.compras.api;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleOCDto(
        Long id,
        Long productoId,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal,
        BigDecimal importeIva) {
}
