package com.techsupply.erp.ventas.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(name = "DetalleCotizacionInputDto", description = "Línea de producto para una cotización")
public record DetalleCotizacionInputDto(
        @Schema(description = "ID del producto", example = "1") @NotNull Long productoId,
        @Schema(description = "Cantidad solicitada", example = "5") @Min(1) int cantidad,
        @Schema(description = "Porcentaje de descuento (0 a 100)", example = "0.00")
        @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal descuentoPct) {
}
