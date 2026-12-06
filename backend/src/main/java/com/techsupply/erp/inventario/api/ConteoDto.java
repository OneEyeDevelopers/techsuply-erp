package com.techsupply.erp.inventario.api;

import com.techsupply.erp.inventario.dominio.EstadoConteo;
import java.time.LocalDate;
import java.util.List;

public record ConteoDto(Long id, String numero, Long almacenId, String almacen,
        LocalDate fecha, String claseAbc, EstadoConteo estado, List<Detalle> detalles) {
    public record Detalle(Long productoId, String sku, String descripcion,
            int cantidadSistema, Integer cantidadContada, Integer diferencia) {
    }
}
