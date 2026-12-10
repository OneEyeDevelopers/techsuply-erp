package com.techsupply.erp.contabilidad.api;

import com.techsupply.erp.contabilidad.dominio.Naturaleza;
import com.techsupply.erp.contabilidad.dominio.TipoCuenta;

public record CuentaContableDto(
        Long id,
        String codigo,
        String nombre,
        TipoCuenta tipo,
        Naturaleza naturaleza,
        int nivel,
        boolean aceptaMovimientos,
        boolean activa,
        Long padreId,
        String padreCodigo) {
}
