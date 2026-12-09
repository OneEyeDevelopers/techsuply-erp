package com.techsupply.erp.ventas.api;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(name = "CreditoDisponibleDto", description = "Resumen de crédito disponible de un cliente")
public record CreditoDisponibleDto(
        Long clienteId,
        String nombreCliente,
        boolean clienteActivo,
        BigDecimal limiteCredito,
        BigDecimal saldoComprometido,
        BigDecimal saldoFacturado,
        BigDecimal saldoTotalUtilizado,
        BigDecimal creditoDisponible) {
}
