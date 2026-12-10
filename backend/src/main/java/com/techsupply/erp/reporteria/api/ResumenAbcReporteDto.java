package com.techsupply.erp.reporteria.api;

import com.techsupply.erp.inventario.api.AnalisisAbcDto;
import java.math.BigDecimal;
import java.util.List;

public record ResumenAbcReporteDto(
        BigDecimal consumoTotal,
        BigDecimal umbralParticipacionPct,
        int totalProductos,
        long productosClaseA,
        long productosClaseB,
        long productosClaseC,
        List<AnalisisAbcDto> detalle) {
}
