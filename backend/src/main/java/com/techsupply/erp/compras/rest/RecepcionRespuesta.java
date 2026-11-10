package com.techsupply.erp.compras.rest;

import com.techsupply.erp.compras.dominio.EstadoRecepcion;
import java.math.BigDecimal;
import java.time.Instant;

public record RecepcionRespuesta(
        Long id,
        Long ordenCompraId,
        Long almacenId,
        Instant fecha,
        EstadoRecepcion estado,
        BigDecimal montoTotal) {
}
