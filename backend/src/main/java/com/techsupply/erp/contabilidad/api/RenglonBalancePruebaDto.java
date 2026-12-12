package com.techsupply.erp.contabilidad.api;

import com.techsupply.erp.contabilidad.dominio.Naturaleza;
import com.techsupply.erp.contabilidad.dominio.TipoCuenta;
import java.math.BigDecimal;

public record RenglonBalancePruebaDto(
        Long cuentaId,
        String codigo,
        String nombre,
        TipoCuenta tipo,
        Naturaleza naturaleza,
        BigDecimal saldoInicialDeudor,
        BigDecimal saldoInicialAcreedor,
        BigDecimal movimientosDebe,
        BigDecimal movimientosHaber,
        BigDecimal saldoFinalDeudor,
        BigDecimal saldoFinalAcreedor) {
}
