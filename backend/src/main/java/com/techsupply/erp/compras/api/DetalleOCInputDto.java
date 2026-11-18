package com.techsupply.erp.compras.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DetalleOCInputDto", description = "Producto y cantidad solicitados")
public record DetalleOCInputDto(
        @Schema(description = "Identificador del producto", example = "1") @NotNull Long productoId,
        @Schema(description = "Cantidad solicitada", example = "10") @Min(1) int cantidad,
        @Schema(description = "Precio unitario", example = "3500.00") @NotNull @DecimalMin("0.0") BigDecimal precioUnitario) {
}
