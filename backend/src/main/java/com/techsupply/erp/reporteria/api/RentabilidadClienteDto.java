package com.techsupply.erp.reporteria.api;

import java.math.BigDecimal;

public record RentabilidadClienteDto(
        Long clienteId,
        String cliente,
        long facturas,
        BigDecimal ingresosNetos,
        BigDecimal costoVentas,
        BigDecimal utilidadBruta,
        BigDecimal margenPorcentaje) {
}
