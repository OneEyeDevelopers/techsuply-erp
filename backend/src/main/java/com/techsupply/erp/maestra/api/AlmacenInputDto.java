package com.techsupply.erp.maestra.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AlmacenInputDto", description = "Datos para crear o actualizar un almacén")
public record AlmacenInputDto(
        @Schema(description = "Código del almacén", example = "ALM-CEN") @NotBlank String codigo,
        @Schema(description = "Nombre del almacén", example = "Almacén Central") @NotBlank String nombre,
        @Schema(description = "Ubicación física", example = "Zona Norte") String ubicacion,
        @Schema(description = "Capacidad", example = "10000") @NotNull @Min(1) Integer capacidad) {
}
