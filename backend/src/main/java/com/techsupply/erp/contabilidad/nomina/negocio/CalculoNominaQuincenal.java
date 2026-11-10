package com.techsupply.erp.contabilidad.nomina.negocio;

import com.techsupply.erp.contabilidad.nomina.dominio.PeriodoNomina;
import com.techsupply.erp.contabilidad.nomina.dominio.ReciboNomina;
import com.techsupply.erp.maestra.dominio.Departamento;
import com.techsupply.erp.maestra.dominio.Empleado;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

public class CalculoNominaQuincenal implements CalculoNomina {

    private final Departamento departamento;
    private final BigDecimal salarioDiario;

    public CalculoNominaQuincenal(Departamento departamento, BigDecimal salarioDiario) {
        if (departamento == null || salarioDiario == null || salarioDiario.signum() < 0) {
            throw new IllegalArgumentException("Departamento y salario diario son obligatorios");
        }
        this.departamento = departamento;
        this.salarioDiario = salarioDiario;
    }

    @Override
    public ReciboNomina calcular(Empleado empleado, PeriodoNomina periodo) {
        if (empleado == null || periodo == null) {
            throw new IllegalArgumentException("Empleado y periodo son obligatorios");
        }
        int dias = (int) (ChronoUnit.DAYS.between(periodo.getFechaInicio(), periodo.getFechaFin()) + 1);
        return new ReciboNomina(periodo, empleado, departamento, dias, 0, salarioDiario,
                salarioDiario.multiply(BigDecimal.valueOf(dias)), BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
