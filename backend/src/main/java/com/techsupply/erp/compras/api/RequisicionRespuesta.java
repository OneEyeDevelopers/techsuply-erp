package com.techsupply.erp.compras.api;

import com.techsupply.erp.compras.dominio.EstadoRequisicion;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(name = "RequisicionRespuesta", description = "Requisición de compra con su detalle")
public record RequisicionRespuesta(
        @Schema(description = "Identificador", example = "1") Long id,
        @Schema(description = "Folio", example = "REQ-000001") String numero,
        @Schema(description = "Fecha de creación") Instant fecha,
        @Schema(description = "Estado", example = "PENDIENTE") EstadoRequisicion estado,
        @Schema(description = "Motivo de rechazo") String motivoRechazo,
        @Schema(description = "Usuario que la creó", example = "1") Long creadaPorUsuarioId,
        @Schema(description = "Detalle de la requisición") List<DetalleRequisicionDto> detalles) {
}
