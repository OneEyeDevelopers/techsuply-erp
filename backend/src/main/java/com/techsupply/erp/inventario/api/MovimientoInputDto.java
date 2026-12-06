package com.techsupply.erp.inventario.api;

import com.techsupply.erp.inventario.dominio.MotivoMovimiento;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "MovimientoInputDto", description = "Salida o entrada controlada de inventario")
public record MovimientoInputDto(
        @NotNull Long productoId,
        @NotNull Long almacenId,
        @NotNull MotivoMovimiento motivo,
        @Min(1) int cantidad,
        @Min(0) java.math.BigDecimal costoUnitario,
        @NotNull String referencia) {
}
