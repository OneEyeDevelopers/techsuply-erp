package com.techsupply.erp.compras.api;

import java.math.BigDecimal;
import java.time.Instant;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DevolucionRespuesta", description = "Devolución a proveedor registrada")
public record DevolucionRespuesta(
        Long id,
        String numero,
        Instant fecha,
        Long recepcionId,
        String recepcionNumero,
        Long productoId,
        String sku,
        String descripcion,
        Long almacenId,
        String almacen,
        int cantidad,
        BigDecimal costoUnitario,
        String motivo,
        Long registradaPorUsuarioId) {
}
