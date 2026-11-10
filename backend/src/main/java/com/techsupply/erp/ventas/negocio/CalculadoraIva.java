package com.techsupply.erp.ventas.negocio;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraIva implements CalculadoraImpuestos {

    @Override
    public BigDecimal calcular(BigDecimal base, BigDecimal tasa) {
        if (base == null || tasa == null || base.signum() < 0 || tasa.signum() < 0
                || tasa.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Base y tasa de IVA inválidas");
        }
        return base.multiply(tasa).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
