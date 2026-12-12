package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BalanceGeneralDto(
        LocalDate fechaCorte,
        List<LineaEstadoFinancieroDto> activos,
        BigDecimal totalActivos,
        List<LineaEstadoFinancieroDto> pasivos,
        BigDecimal totalPasivos,
        List<LineaEstadoFinancieroDto> capital,
        BigDecimal resultadoEjercicio,
        BigDecimal totalCapital,
        BigDecimal totalPasivoMasCapital,
        boolean cuadrado) {
}
