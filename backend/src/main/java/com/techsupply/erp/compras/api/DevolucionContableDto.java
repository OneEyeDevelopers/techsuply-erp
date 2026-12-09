package com.techsupply.erp.compras.api;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Datos contables de una devolución a proveedor, para cancelar la parte
 * proporcional de la cuenta por pagar.
 */
@Schema(name = "DevolucionContableDto", description = "Base e IVA de una devolución a proveedor")
public record DevolucionContableDto(
        Long devolucionId,
        String numero,
        Long recepcionId,
        Long proveedorId,
        BigDecimal base,
        BigDecimal iva,
        BigDecimal total) {
}
