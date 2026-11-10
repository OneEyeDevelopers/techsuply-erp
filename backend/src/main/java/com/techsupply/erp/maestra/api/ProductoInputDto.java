package com.techsupply.erp.maestra.api;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductoInputDto(
        @NotBlank String sku,
        @NotBlank String descripcion,
        @NotBlank String unidadMedida,
        @NotNull @DecimalMin("0.0") BigDecimal precio,
        @NotNull @DecimalMin("0.0") BigDecimal tasaIva,
        @NotNull Long lineaProductoId) {
}
