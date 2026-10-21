package com.techsupply.erp.ventas.negocio;

import java.math.BigDecimal;

public interface CalculadoraImpuestos {
    BigDecimal calcular(BigDecimal base, BigDecimal tasa);
}
