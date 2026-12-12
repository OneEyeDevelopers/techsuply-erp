package com.techsupply.erp.ventas.api;

import com.techsupply.erp.ventas.dominio.MedioPago;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoDto(
        Long id,
        Long facturaId,
        BigDecimal monto,
        LocalDate fecha,
        MedioPago medio,
        String referencia,
        Long registradoPorUsuarioId) {
}
