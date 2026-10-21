package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.maestra.dominio.Empleado;
import java.math.BigDecimal;

public class ComisionPorPorcentaje implements CalculadoraComision {

    private final BigDecimal porcentaje;

    public ComisionPorPorcentaje(BigDecimal porcentaje) {
        if (porcentaje == null || porcentaje.signum() < 0
                || porcentaje.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("El porcentaje de comisión es inválido");
        }
        this.porcentaje = porcentaje;
    }

    @Override
    public BigDecimal calcular(Empleado vendedor, BigDecimal ventasNetasCobradas) {
        if (vendedor == null || ventasNetasCobradas == null || ventasNetasCobradas.signum() < 0) {
            throw new IllegalArgumentException("Vendedor y ventas cobradas son obligatorios");
        }
        return ventasNetasCobradas.multiply(porcentaje)
                .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
    }
}
