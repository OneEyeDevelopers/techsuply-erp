package com.techsupply.erp.maestra.api;

public record ProveedorDto(
        Long id,
        String nombre,
        String identificadorFiscal,
        String contacto,
        String telefono,
        String correo,
        String direccion,
        Integer diasCredito,
        boolean activo) {
}
