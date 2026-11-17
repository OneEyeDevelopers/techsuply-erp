package com.techsupply.erp.compras.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record RecepcionDetalleInputDto(
        @NotNull Long detalleOcId,
        @Min(1) int cantidadRecibida) {
}
