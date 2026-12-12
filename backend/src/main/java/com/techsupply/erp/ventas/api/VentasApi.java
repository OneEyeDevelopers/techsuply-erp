package com.techsupply.erp.ventas.api;

public interface VentasApi {

    CreditoDisponibleDto consultarCreditoDisponible(Long clienteId);

    RemisionContableDto consultarRemisionContable(Long remisionId);

    FacturaContableDto consultarFacturaContable(Long facturaId);

    PagoContableDto consultarPagoContable(Long pagoId);

    FacturaDto emitirFacturaDesdeRemision(Long remisionId);
}
