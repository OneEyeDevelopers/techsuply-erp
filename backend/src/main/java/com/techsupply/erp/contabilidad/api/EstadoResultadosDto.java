package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record EstadoResultadosDto(
        LocalDate desde,
        LocalDate hasta,
        List<LineaEstadoFinancieroDto> ingresos,
        BigDecimal totalIngresos,
        List<LineaEstadoFinancieroDto> costos,
        BigDecimal totalCostos,
        BigDecimal utilidadBruta,
        List<LineaEstadoFinancieroDto> gastos,
        BigDecimal totalGastos,
        BigDecimal utilidadNeta) {
}
