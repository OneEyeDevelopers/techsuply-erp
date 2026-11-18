package com.techsupply.erp.maestra.api;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ProductoInputDto", description = "Datos para crear o actualizar un producto")
public record ProductoInputDto(
        @Schema(description = "Código SKU", example = "CMP-000001") @NotBlank String sku,
        @Schema(description = "Descripción", example = "Procesador Intel Core i5") @NotBlank String descripcion,
        @Schema(description = "Unidad de medida", example = "pieza") @NotBlank String unidadMedida,
        @Schema(description = "Precio unitario", example = "3500.00") @NotNull @DecimalMin("0.0") BigDecimal precio,
        @Schema(description = "Tasa de IVA", example = "16.00") @NotNull @DecimalMin("0.0") BigDecimal tasaIva,
        @Schema(description = "Identificador de la línea", example = "1") @NotNull Long lineaProductoId) {
}
