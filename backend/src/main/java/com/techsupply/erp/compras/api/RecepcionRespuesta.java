package com.techsupply.erp.compras.api;

import com.techsupply.erp.compras.dominio.EstadoRecepcion;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "RecepcionRespuesta", description = "Recepción registrada")
public record RecepcionRespuesta(
        @Schema(description = "Identificador", example = "1") Long id,
        @Schema(description = "Folio", example = "REC-000001") String numero,
        @Schema(description = "Orden de compra", example = "1") Long ordenCompraId,
        @Schema(description = "Almacén", example = "1") Long almacenId,
        @Schema(description = "Fecha de recepción") Instant fecha,
        @Schema(description = "Estado", example = "CONFIRMADA") EstadoRecepcion estado,
        @Schema(description = "Monto recibido", example = "40600.00") BigDecimal montoTotal,
        @Schema(description = "Líneas recibidas") List<DetalleRecepcionDto> detalles) {
}
