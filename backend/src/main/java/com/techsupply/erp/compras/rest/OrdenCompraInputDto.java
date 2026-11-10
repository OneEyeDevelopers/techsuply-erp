package com.techsupply.erp.compras.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OrdenCompraInputDto(
        @NotNull Long proveedorId,
        @NotEmpty List<@Valid DetalleOCInputDto> detalles) {
}
