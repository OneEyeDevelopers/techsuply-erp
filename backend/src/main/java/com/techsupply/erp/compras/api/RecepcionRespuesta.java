package com.techsupply.erp.compras.api;

import com.techsupply.erp.compras.dominio.EstadoRecepcion;
import java.math.BigDecimal;
import java.time.Instant;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "RecepcionRespuesta", description = "Recepción registrada")
public record RecepcionRespuesta(
        @Schema(description = "Identificador", example = "1") Long id,
        @Schema(description = "Orden de compra", example = "1") Long ordenCompraId,
        @Schema(description = "Almacén", example = "1") Long almacenId,
        @Schema(description = "Fecha de recepción") Instant fecha,
        @Schema(description = "Estado", example = "RECIBIDA") EstadoRecepcion estado,
        @Schema(description = "Monto recibido", example = "40600.00") BigDecimal montoTotal) {
}
