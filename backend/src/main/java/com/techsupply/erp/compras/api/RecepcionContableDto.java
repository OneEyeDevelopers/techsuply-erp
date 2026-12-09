package com.techsupply.erp.compras.api;

import java.math.BigDecimal;
import java.time.Instant;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Datos contables de una recepción confirmada. Permite a Contabilidad armar el
 * asiento de cuenta por pagar sin depender de entidades JPA (AR-05).
 */
@Schema(name = "RecepcionContableDto", description = "Base e IVA de una recepción confirmada")
public record RecepcionContableDto(
        Long recepcionId,
        String numero,
        Instant fecha,
        Long proveedorId,
        Long almacenId,
        BigDecimal base,
        BigDecimal iva,
        BigDecimal total) {
}
