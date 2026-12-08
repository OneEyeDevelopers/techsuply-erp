package com.techsupply.erp.ventas.api;

import com.techsupply.erp.ventas.dominio.CanalVenta;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(name = "ConvertirCotizacionDto", description = "Parámetros para convertir una cotización vigente en orden de venta")
public record ConvertirCotizacionDto(
        @Schema(description = "ID del almacén de surtido", example = "1") @NotNull Long almacenId,
        @Schema(description = "Canal de venta", example = "INTERNO") CanalVenta canal) {
}
