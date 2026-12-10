package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FlujoCajaDto(
        LocalDate desde,
        LocalDate hasta,
        BigDecimal saldoInicialEfectivo,
        List<RenglonFlujoCajaDto> conceptos,
        BigDecimal totalEntradas,
        BigDecimal totalSalidas,
        BigDecimal flujoNetoPeriodo,
        BigDecimal saldoFinalEfectivo) {
}
