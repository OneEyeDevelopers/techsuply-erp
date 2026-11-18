package com.techsupply.erp.maestra.api;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ProveedorDto", description = "Información de un proveedor")
public record ProveedorDto(
        @Schema(description = "Identificador", example = "1") Long id,
        @Schema(description = "Nombre", example = "TechImport S.A.") String nombre,
        @Schema(description = "Identificador fiscal", example = "TIMP010101A1") String identificadorFiscal,
        @Schema(description = "Contacto", example = "Ventas Corporativas") String contacto,
        @Schema(description = "Teléfono", example = "555-1001") String telefono,
        @Schema(description = "Correo", example = "ventas@techimport.com") String correo,
        @Schema(description = "Dirección", example = "Av. Industrial 123") String direccion,
        @Schema(description = "Días de crédito", example = "30") Integer diasCredito,
        @Schema(description = "Indica si está activo", example = "true") boolean activo) {
}
