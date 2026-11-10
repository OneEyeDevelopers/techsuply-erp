package com.techsupply.erp.maestra.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProveedorInputDto(
        @NotBlank String nombre,
        String identificadorFiscal,
        String contacto,
        String telefono,
        String correo,
        String direccion,
        @NotNull @Min(0) Integer diasCredito) {
}
