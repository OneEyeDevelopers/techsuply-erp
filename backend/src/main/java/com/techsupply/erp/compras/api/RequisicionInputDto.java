package com.techsupply.erp.compras.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "RequisicionInputDto", description = "Datos para crear una requisición")
public record RequisicionInputDto(
        @Schema(description = "Detalle de productos solicitados")
                @NotEmpty List<@Valid DetalleRequisicionInputDto> detalles) {
}
