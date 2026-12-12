package com.techsupply.erp.contabilidad.api;

import com.techsupply.erp.contabilidad.dominio.EstadoPeriodo;
import java.time.Instant;

public record PeriodoContableDto(
        Long id,
        int anio,
        int mes,
        String etiqueta,
        EstadoPeriodo estado,
        Long cerradoPorUsuarioId,
        Instant fechaCierre) {
}
