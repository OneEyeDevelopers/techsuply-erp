package com.techsupply.erp.maestra.api;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ProductoInputDto", description = "Datos para crear o actualizar un producto")
public record ProductoInputDto(
        @Schema(description = "Código SKU (opcional: si se omite, el sistema lo genera)",
                example = "CMP-000001") String sku,
        @Schema(description = "Descripción", example = "Procesador Intel Core i5") @NotBlank String descripcion,
        @Schema(description = "Unidad de medida", example = "pieza") @NotBlank String unidadMedida,
        @Schema(description = "Precio unitario", example = "3500.00") @NotNull @DecimalMin("0.0") BigDecimal precio,
        @Schema(description = "Tasa de IVA", example = "16.00") @NotNull @DecimalMin("0.0") BigDecimal tasaIva,
        @Schema(description = "Identificador de la línea", example = "1") @NotNull Long lineaProductoId,
        @Schema(description = "Proveedor principal", example = "1") Long proveedorPrincipalId,
        @Schema(description = "Umbral mínimo de stock", example = "10") @Min(0) Integer umbralMinimo,
        @Schema(description = "Cantidad de reorden", example = "50") @Min(1) Integer cantidadReorden,
        @Schema(description = "Stock de seguridad", example = "5") @Min(0) Integer stockSeguridad,
        @Schema(description = "Código anterior (migración)", example = "LEG-8823") String codigoAnterior) {
}
