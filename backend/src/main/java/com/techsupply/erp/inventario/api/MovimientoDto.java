package com.techsupply.erp.inventario.api;

import com.techsupply.erp.inventario.dominio.MotivoMovimiento;
import com.techsupply.erp.inventario.dominio.TipoMovimiento;
import java.math.BigDecimal;
import java.time.Instant;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "MovimientoDto", description = "Movimiento inmutable del kardex")
public record MovimientoDto(
        Long id,
        Long productoId,
        String sku,
        String descripcion,
        Long almacenId,
        String almacen,
        TipoMovimiento tipo,
        MotivoMovimiento motivo,
        int cantidad,
        BigDecimal costoUnitario,
        Instant fecha,
        Long usuarioId,
        String referencia,
        int saldoPosterior) {
}
