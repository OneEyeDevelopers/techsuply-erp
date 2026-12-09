package com.techsupply.erp.compras.api;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Datos contables de una orden de compra emitida, para el asiento de compromiso.
 */
@Schema(name = "OrdenContableDto", description = "Base e IVA de una orden de compra")
public record OrdenContableDto(
        Long ordenId,
        String numero,
        Long proveedorId,
        BigDecimal base,
        BigDecimal iva,
        BigDecimal total) {
}
