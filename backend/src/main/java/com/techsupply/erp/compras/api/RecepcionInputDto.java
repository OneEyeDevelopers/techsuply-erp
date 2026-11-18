package com.techsupply.erp.compras.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "RecepcionInputDto", description = "Datos para registrar una recepción")
public record RecepcionInputDto(
        @Schema(description = "Identificador del almacén", example = "1") @NotNull Long almacenId,
        @Schema(description = "Detalles recibidos") @NotEmpty List<@Valid RecepcionDetalleInputDto> detalles) {
}
