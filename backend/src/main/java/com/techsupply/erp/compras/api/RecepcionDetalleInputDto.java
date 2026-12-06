package com.techsupply.erp.compras.api;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import com.techsupply.erp.compras.dominio.EstadoCalidad;

@Schema(name = "RecepcionDetalleInputDto", description = "Línea recibida contra un detalle de OC")
public record RecepcionDetalleInputDto(
        @Schema(description = "Identificador del detalle de OC", example = "1")
                @NotNull Long detalleOcId,
        @Schema(description = "Cantidad recibida", example = "5") @Min(1) int cantidadRecibida,
        @Schema(description = "Precio unitario recibido (si difiere del de la orden, requiere autorización)",
                example = "3550.00") @DecimalMin("0.0") BigDecimal precioUnitarioRecibido,
        @Schema(description = "Estado de calidad", example = "ACEPTADA") EstadoCalidad estadoCalidad,
        @Schema(description = "Motivo de rechazo (obligatorio si la calidad es RECHAZADA)")
                String motivoRechazo) {
}
