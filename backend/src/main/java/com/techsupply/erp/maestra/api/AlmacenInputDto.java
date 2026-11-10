package com.techsupply.erp.maestra.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AlmacenInputDto(
        @NotBlank String codigo,
        @NotBlank String nombre,
        String ubicacion,
        @NotNull @Min(1) Integer capacidad) {
}
