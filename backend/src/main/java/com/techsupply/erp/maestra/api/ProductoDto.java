package com.techsupply.erp.maestra.api;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ProductoDto", description = "Información de un producto")
public record ProductoDto(
        @Schema(description = "Identificador", example = "1") Long id,
        @Schema(description = "Código SKU", example = "CMP-000001") String sku,
        @Schema(description = "Descripción", example = "Procesador Intel Core i5") String descripcion,
        @Schema(description = "Unidad de medida", example = "pieza") String unidadMedida,
        @Schema(description = "Precio", example = "3500.00") BigDecimal precio,
        @Schema(description = "Tasa de IVA", example = "16.00") BigDecimal tasaIva,
        @Schema(description = "Línea de producto", example = "1") Long lineaProductoId,
        @Schema(description = "Proveedor principal", example = "1") Long proveedorPrincipalId,
        @Schema(description = "Umbral mínimo", example = "10") Integer umbralMinimo,
        @Schema(description = "Cantidad de reorden", example = "50") Integer cantidadReorden,
        @Schema(description = "Stock de seguridad", example = "5") Integer stockSeguridad,
        @Schema(description = "Código anterior", example = "LEG-8823") String codigoAnterior,
        @Schema(description = "Indica si está activo", example = "true") boolean activo) {
}
