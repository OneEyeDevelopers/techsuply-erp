package com.techsupply.erp.reporteria.api;

public record CatalogoReporteDto(
        String clave,
        String nombre,
        String categoria,
        String descripcion,
        boolean prioritario) {
}
