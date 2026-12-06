package com.techsupply.erp.inventario.api;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ResumenInventarioDto", description = "Indicadores generales de inventario")
public record ResumenInventarioDto(
        long productosConExistencia,
        long unidadesFisicas,
        BigDecimal valorInventario,
        long alertasActivas,
        long ajustesPendientes) {
}
