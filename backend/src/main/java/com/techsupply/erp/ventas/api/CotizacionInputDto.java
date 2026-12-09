package com.techsupply.erp.ventas.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Schema(name = "CotizacionInputDto", description = "Datos para crear una cotización en borrador")
public record CotizacionInputDto(
        @Schema(description = "ID del cliente", example = "1") @NotNull Long clienteId,
        @Schema(description = "ID del empleado vendedor", example = "1") @NotNull Long vendedorId,
        @Schema(description = "Fecha límite de vigencia", example = "2026-12-31") @NotNull LocalDate fechaVigencia,
        @Schema(description = "Partidas de la cotización") @NotEmpty @Valid List<DetalleCotizacionInputDto> detalles) {
}
