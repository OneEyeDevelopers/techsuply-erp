package com.techsupply.erp.contabilidad.nomina.negocio;

import com.techsupply.erp.contabilidad.nomina.dominio.PeriodoNomina;
import com.techsupply.erp.contabilidad.nomina.dominio.ReciboNomina;
import com.techsupply.erp.maestra.dominio.Empleado;

public interface CalculoNomina {
    ReciboNomina calcular(Empleado empleado, PeriodoNomina periodo);
}
