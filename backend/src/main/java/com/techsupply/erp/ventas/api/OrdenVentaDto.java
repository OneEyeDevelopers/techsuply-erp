package com.techsupply.erp.ventas.api;

import com.techsupply.erp.ventas.dominio.CanalVenta;
import com.techsupply.erp.ventas.dominio.EstadoOrdenVenta;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrdenVentaDto(
        Long id,
        String numero,
        Instant fecha,
        CanalVenta canal,
        EstadoOrdenVenta estado,
        BigDecimal total,
        Long clienteId,
        Long almacenId,
        Long vendedorId,
        Long cotizacionId,
        List<DetalleOVDto> detalles) {
}
