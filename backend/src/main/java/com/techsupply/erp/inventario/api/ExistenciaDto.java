package com.techsupply.erp.inventario.api;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ExistenciaDto", description = "Existencia de un producto en un almacén")
public record ExistenciaDto(
        Long id,
        Long productoId,
        String sku,
        String descripcion,
        Long almacenId,
        String almacen,
        int cantidadFisica,
        int cantidadReservada,
        int disponible,
        BigDecimal costoPromedio,
        Integer umbralMinimo,
        boolean stockBajo) {
}
