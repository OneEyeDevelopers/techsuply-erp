package com.techsupply.erp.contabilidad.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "ReabrirPeriodoDto", description = "Motivo obligatorio para reabrir un periodo contable cerrado")
public record ReabrirPeriodoDto(
        @Schema(description = "Justificación de la reapertura", example = "Ajuste de cierre fiscal autorizado por Dirección")
        @NotBlank @Size(max = 300) String motivo) {
}
