package com.techsupply.erp.ventas.api;

import java.time.Instant;
import java.util.List;

public record RemisionDto(
        Long id,
        String numero,
        Instant fecha,
        Long ordenVentaId,
        Long almacenId,
        List<DetalleRemisionDto> detalles) {
}
