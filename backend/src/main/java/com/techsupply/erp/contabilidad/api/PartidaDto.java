package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;

public record PartidaDto(
        int linea,
        Long cuentaId,
        String codigoCuenta,
        String nombreCuenta,
        BigDecimal debe,
        BigDecimal haber) {
}
