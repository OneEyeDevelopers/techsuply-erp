package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;

public record PartidaInputDto(
        String codigoCuenta,
        BigDecimal debe,
        BigDecimal haber) {

    public static PartidaInputDto cargo(String codigoCuenta, BigDecimal monto) {
        return new PartidaInputDto(codigoCuenta, monto, BigDecimal.ZERO);
    }

    public static PartidaInputDto abono(String codigoCuenta, BigDecimal monto) {
        return new PartidaInputDto(codigoCuenta, BigDecimal.ZERO, monto);
    }
}
