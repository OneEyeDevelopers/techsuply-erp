package com.techsupply.erp.maestra.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(name = "ClienteInputDto", description = "Datos para crear o actualizar un cliente")
public record ClienteInputDto(
        @Schema(description = "Nombre o razón social", example = "Comercializadora del Golfo S.A.") @NotBlank String nombre,
        @Schema(description = "RFC o identificador fiscal", example = "CGO990101ABC") String identificadorFiscal,
        @Schema(description = "Persona de contacto", example = "Laura Méndez") String contacto,
        @Schema(description = "Teléfono", example = "272-100-2030") String telefono,
        @Schema(description = "Correo electrónico", example = "compras@cgolf.com") String correo,
        @Schema(description = "Dirección fiscal o de entrega", example = "Blvd. Oriente 450") String direccion,
        @Schema(description = "Límite de crédito autorizado", example = "50000.00") @NotNull @DecimalMin("0.00") BigDecimal limiteCredito,
        @Schema(description = "Plazo de crédito en días", example = "30") @NotNull @Min(0) Integer plazoCreditoDias) {
}
