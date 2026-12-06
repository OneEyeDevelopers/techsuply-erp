package com.techsupply.erp.compras.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DevolucionInputDto", description = "Datos para registrar una devolución a proveedor")
public record DevolucionInputDto(
        @Schema(description = "Recepción contra la que se devuelve", example = "1")
                @NotNull Long recepcionId,
        @Schema(description = "Línea de recepción a devolver", example = "1")
                @NotNull Long detalleRecepcionId,
        @Schema(description = "Cantidad devuelta", example = "2") @Min(1) int cantidad,
        @Schema(description = "Motivo de la devolución", example = "Producto dañado en almacén")
                @NotBlank @Size(max = 300) String motivo) {
}
