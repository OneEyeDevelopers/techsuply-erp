package com.techsupply.erp.compras.api;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DetalleOCDto", description = "Detalle de una orden de compra")
public record DetalleOCDto(
        @Schema(description = "Identificador", example = "1") Long id,
        @Schema(description = "Producto", example = "1") Long productoId,
        @Schema(description = "SKU del producto", example = "CMP-000001") String sku,
        @Schema(description = "Descripción del producto") String descripcion,
        @Schema(description = "Cantidad", example = "10") int cantidad,
        @Schema(description = "Cantidad pendiente por recibir", example = "5") int cantidadPendiente,
        @Schema(description = "Precio unitario", example = "3500.00") BigDecimal precioUnitario,
        @Schema(description = "Subtotal", example = "35000.00") BigDecimal subtotal,
        @Schema(description = "Importe de IVA", example = "5600.00") BigDecimal importeIva) {
}
