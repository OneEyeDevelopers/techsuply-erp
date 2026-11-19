package com.techsupply.erp.compras.api;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DetalleRequisicionDto", description = "Línea de una requisición")
public record DetalleRequisicionDto(
        @Schema(description = "Producto", example = "1") Long productoId,
        @Schema(description = "SKU", example = "CMP-000001") String sku,
        @Schema(description = "Descripción", example = "Procesador Intel Core i5") String descripcion,
        @Schema(description = "Cantidad solicitada", example = "50") int cantidad) {
}
