package com.techsupply.erp.reporteria.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MargenOperativoDto(
        LocalDate desde,
        LocalDate hasta,
        BigDecimal ingresosOperativos,
        BigDecimal costoVentas,
        BigDecimal utilidadBruta,
        BigDecimal gastosOperativos,
        BigDecimal utilidadOperativa,
        BigDecimal margenOperativoPct) {
}
