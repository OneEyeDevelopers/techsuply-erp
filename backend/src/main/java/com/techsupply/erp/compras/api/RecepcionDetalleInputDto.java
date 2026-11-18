package com.techsupply.erp.compras.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "RecepcionDetalleInputDto", description = "Cantidad recibida por detalle")
public record RecepcionDetalleInputDto(
        @Schema(description = "Identificador del detalle de OC", example = "1") @NotNull Long detalleOcId,
        @Schema(description = "Cantidad recibida", example = "5") @Min(1) int cantidadRecibida) {
}
