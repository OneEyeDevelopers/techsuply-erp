package com.techsupply.erp.maestra.api;

import java.math.BigDecimal;
import java.time.Instant;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "HistorialPrecioDto", description = "Precio histórico de un proveedor para un producto")
public record HistorialPrecioDto(
        @Schema(description = "Identificador") Long id,
        @Schema(description = "Proveedor") Long proveedorId,
        @Schema(description = "Producto") Long productoId,
        @Schema(description = "SKU del producto") String sku,
        @Schema(description = "Precio registrado") BigDecimal precio,
        @Schema(description = "Fecha del registro") Instant fecha) {
}
