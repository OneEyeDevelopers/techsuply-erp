package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;

public record LineaEstadoFinancieroDto(
        Long cuentaId,
        String codigo,
        String nombre,
        BigDecimal saldo) {
}
