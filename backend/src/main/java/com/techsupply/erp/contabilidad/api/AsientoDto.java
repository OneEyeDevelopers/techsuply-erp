package com.techsupply.erp.contabilidad.api;

import java.time.LocalDate;
import java.util.List;

public record AsientoDto(
        Long id,
        String numero,
        LocalDate fecha,
        Long periodoId,
        String periodoEtiqueta,
        String descripcion,
        String origenTipo,
        Long origenId,
        String origenNumero,
        Long usuarioId,
        List<PartidaDto> partidas) {
}
