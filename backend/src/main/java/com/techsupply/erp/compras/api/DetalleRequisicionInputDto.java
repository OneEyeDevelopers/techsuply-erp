package com.techsupply.erp.compras.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DetalleRequisicionInputDto", description = "Producto y cantidad de una requisición")
public record DetalleRequisicionInputDto(
        @Schema(description = "Producto", example = "1") @NotNull Long productoId,
        @Schema(description = "Cantidad solicitada", example = "50") @Min(1) int cantidad) {
}
