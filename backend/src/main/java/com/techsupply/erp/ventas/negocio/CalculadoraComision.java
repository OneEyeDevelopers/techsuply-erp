package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.maestra.dominio.Empleado;
import java.math.BigDecimal;

public interface CalculadoraComision {
    BigDecimal calcular(Empleado vendedor, BigDecimal ventasNetasCobradas);
}
