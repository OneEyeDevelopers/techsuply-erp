package com.techsupply.erp.inventario.api;

import com.techsupply.erp.inventario.dominio.EstadoAlerta;
import com.techsupply.erp.inventario.dominio.TipoAlerta;
import java.time.Instant;

public record AlertaDto(
        Long id,
        Long productoId,
        String sku,
        String descripcion,
        TipoAlerta tipo,
        EstadoAlerta estado,
        Instant fechaGeneracion,
        Instant fechaResolucion) {
}
