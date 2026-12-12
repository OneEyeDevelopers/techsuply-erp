package com.techsupply.erp.contabilidad.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

@Schema(name = "AsientoManualInputDto", description = "Datos para registrar un asiento contable manual (RF-029.1)")
public record AsientoManualInputDto(
        @NotNull LocalDate fecha,
        @NotBlank @Size(max = 300) String descripcion,
        @NotEmpty @Size(min = 2) List<@Valid PartidaInputDto> partidas) {
}
