package com.techsupply.erp.maestra.api;

public record AlmacenDto(
        Long id,
        String codigo,
        String nombre,
        String ubicacion,
        Integer capacidad,
        boolean activo) {
}
