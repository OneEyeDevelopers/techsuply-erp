package com.techsupply.erp.ventas.api;

public interface VentasApi {

    CreditoDisponibleDto consultarCreditoDisponible(Long clienteId);
}
