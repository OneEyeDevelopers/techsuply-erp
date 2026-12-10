package com.techsupply.erp.contabilidad.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface ContabilidadApi {

    PresupuestoDto consultarPresupuesto(Long departamentoId);

    AsientoDto registrarAsiento(String origenTipo, Long origenId, String origenNumero,
            Instant fechaOcurrencia, String descripcion, Long usuarioId,
            List<PartidaInputDto> partidas);

    record PresupuestoDto(BigDecimal disponible, BigDecimal comprometido) {
    }
}
