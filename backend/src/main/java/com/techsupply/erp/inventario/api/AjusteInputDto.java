package com.techsupply.erp.inventario.api;

import com.techsupply.erp.inventario.dominio.TipoAjuste;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AjusteInputDto", description = "Solicitud de ajuste de inventario")
public record AjusteInputDto(
        @NotNull Long productoId,
        @NotNull Long almacenId,
        @NotNull TipoAjuste tipo,
        @Min(1) int cantidad,
        @NotBlank String motivo) {
}
