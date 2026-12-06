package com.techsupply.erp.compras.api;

import com.techsupply.erp.compras.dominio.EstadoCalidad;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "DetalleRecepcionDto", description = "Línea recibida con su resultado de calidad")
public record DetalleRecepcionDto(
        @Schema(description = "Producto", example = "1") Long productoId,
        @Schema(description = "SKU", example = "CMP-000001") String sku,
        @Schema(description = "Descripción") String descripcion,
        @Schema(description = "Cantidad recibida", example = "5") int cantidad,
        @Schema(description = "Precio unitario recibido") BigDecimal precioUnitarioRecibido,
        @Schema(description = "Estado de calidad", example = "ACEPTADA") EstadoCalidad estadoCalidad,
        @Schema(description = "Motivo de rechazo") String motivoRechazo,
        @Schema(description = "Identificador de la línea de recepción", example = "1")
                Long detalleRecepcionId) {
}
