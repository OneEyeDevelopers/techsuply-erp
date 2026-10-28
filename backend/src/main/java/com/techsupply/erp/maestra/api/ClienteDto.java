package com.techsupply.erp.maestra.api;

import java.math.BigDecimal;

public record ClienteDto(
        Long id,
        String nombre,
        String identificadorFiscal,
        String contacto,
        String telefono,
        String correo,
        String direccion,
        BigDecimal limiteCredito,
        Integer plazoCreditoDias,
        boolean activo) {
}
