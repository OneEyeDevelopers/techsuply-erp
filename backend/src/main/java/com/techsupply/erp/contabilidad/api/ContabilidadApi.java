package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;

public interface ContabilidadApi {

    PresupuestoDto consultarPresupuesto(Long departamentoId);

    record PresupuestoDto(BigDecimal disponible, BigDecimal comprometido) {
    }
}
