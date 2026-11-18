package com.techsupply.erp.maestra.api;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AlmacenDto", description = "Información de un almacén")
public record AlmacenDto(
        @Schema(description = "Identificador", example = "1") Long id,
        @Schema(description = "Código", example = "ALM-CEN") String codigo,
        @Schema(description = "Nombre", example = "Almacén Central") String nombre,
        @Schema(description = "Ubicación", example = "Zona Norte") String ubicacion,
        @Schema(description = "Capacidad", example = "10000") Integer capacidad,
        @Schema(description = "Indica si está activo", example = "true") boolean activo) {
}
