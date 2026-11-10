package com.techsupply.erp.compras.rest;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record DetalleOCInputDto(
        @NotNull Long productoId,
        @Min(1) int cantidad,
        @NotNull @DecimalMin("0.0") BigDecimal precioUnitario) {
}
