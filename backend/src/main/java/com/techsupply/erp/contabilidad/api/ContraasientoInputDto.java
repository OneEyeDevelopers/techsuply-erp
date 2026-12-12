package com.techsupply.erp.contabilidad.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(name = "ContraasientoInputDto", description = "Motivo opcional al generar un contraasiento de reversa")
public record ContraasientoInputDto(
        @Size(max = 250) String motivo) {
}
