package com.techsupply.erp.compras.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record RecepcionInputDto(
        @NotNull Long almacenId,
        @NotEmpty List<@Valid RecepcionDetalleInputDto> detalles) {
}
