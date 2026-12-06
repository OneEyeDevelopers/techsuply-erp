package com.techsupply.erp.compras.api;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "RechazoRequisicionDto", description = "Motivo del rechazo de una requisición")
public record RechazoRequisicionDto(
        @Schema(description = "Motivo del rechazo", example = "Presupuesto insuficiente")
                @NotBlank String motivo) {
}
