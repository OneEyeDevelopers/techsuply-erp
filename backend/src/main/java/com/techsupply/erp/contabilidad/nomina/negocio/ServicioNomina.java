package com.techsupply.erp.contabilidad.nomina.negocio;

import com.techsupply.erp.contabilidad.nomina.dominio.PeriodoNomina;
import com.techsupply.erp.contabilidad.nomina.dominio.ReciboNomina;
import com.techsupply.erp.maestra.dominio.Empleado;

public class ServicioNomina {

    private final CalculoNomina calculoNomina;

    public ServicioNomina(CalculoNomina calculoNomina) {
        if (calculoNomina == null) {
            throw new IllegalArgumentException("El cálculo de nómina es obligatorio");
        }
        this.calculoNomina = calculoNomina;
    }

    public ReciboNomina calcular(Empleado empleado, PeriodoNomina periodo) {
        return calculoNomina.calcular(empleado, periodo);
    }
}
