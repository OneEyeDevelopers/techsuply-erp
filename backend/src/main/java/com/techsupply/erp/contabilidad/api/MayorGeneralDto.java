package com.techsupply.erp.contabilidad.api;

import com.techsupply.erp.contabilidad.dominio.Naturaleza;
import com.techsupply.erp.contabilidad.dominio.TipoCuenta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MayorGeneralDto(
        Long cuentaId,
        String codigoCuenta,
        String nombreCuenta,
        TipoCuenta tipo,
        Naturaleza naturaleza,
        LocalDate desde,
        LocalDate hasta,
        BigDecimal saldoInicial,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        BigDecimal saldoFinal,
        List<MovimientoMayorDto> movimientos) {
}
