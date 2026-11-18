package com.techsupply.erp.maestra.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ProveedorInputDto", description = "Datos para crear o actualizar un proveedor")
public record ProveedorInputDto(
        @Schema(description = "Nombre comercial", example = "TechImport S.A.") @NotBlank String nombre,
        @Schema(description = "RFC o identificador fiscal", example = "TIMP010101A1") String identificadorFiscal,
        @Schema(description = "Persona de contacto", example = "Ventas Corporativas") String contacto,
        @Schema(description = "Teléfono", example = "555-1001") String telefono,
        @Schema(description = "Correo electrónico", example = "ventas@techimport.com") String correo,
        @Schema(description = "Dirección", example = "Av. Industrial 123") String direccion,
        @Schema(description = "Días de crédito", example = "30") @NotNull @Min(0) Integer diasCredito) {
}
