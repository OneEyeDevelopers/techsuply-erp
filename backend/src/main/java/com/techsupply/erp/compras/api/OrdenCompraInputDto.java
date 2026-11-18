package com.techsupply.erp.compras.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "OrdenCompraInputDto", description = "Datos para crear una orden de compra")
public record OrdenCompraInputDto(
        @Schema(description = "Identificador del proveedor", example = "1") @NotNull Long proveedorId,
        @Schema(description = "Detalles de productos solicitados") @NotEmpty List<@Valid DetalleOCInputDto> detalles) {
}
