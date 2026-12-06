package com.techsupply.erp.inventario.api;

import com.techsupply.erp.inventario.dominio.EstadoAjuste;
import com.techsupply.erp.inventario.dominio.TipoAjuste;
import java.time.Instant;

public record AjusteDto(
        Long id,
        String numero,
        Long productoId,
        String sku,
        String descripcion,
        Long almacenId,
        String almacen,
        TipoAjuste tipo,
        int cantidad,
        String motivo,
        EstadoAjuste estado,
        Instant fecha,
        Long solicitadoPorUsuarioId,
        Long autorizadoPorUsuarioId) {
}
