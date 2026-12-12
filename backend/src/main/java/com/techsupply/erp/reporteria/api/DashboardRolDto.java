package com.techsupply.erp.reporteria.api;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record DashboardRolDto(
        String rol,
        LocalDate desde,
        LocalDate hasta,
        Instant generadoEn,
        boolean desdeCache,
        List<KpiDashboardDto> indicadores) {
}
