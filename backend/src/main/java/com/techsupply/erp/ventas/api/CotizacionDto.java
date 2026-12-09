package com.techsupply.erp.ventas.api;

import com.techsupply.erp.ventas.dominio.EstadoCotizacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CotizacionDto(
        Long id,
        String numero,
        LocalDate fecha,
        LocalDate fechaVigencia,
        EstadoCotizacion estado,
        BigDecimal total,
        Long clienteId,
        Long vendedorId,
        List<DetalleCotizacionDto> detalles) {
}
