package com.techsupply.erp.maestra.api;

import java.time.LocalDate;

public record EmpleadoDto(
        Long id,
        String numeroEmpleado,
        String nombre,
        String apellidos,
        LocalDate fechaNacimiento,
        String telefono,
        String correo,
        String direccion,
        LocalDate fechaIngreso,
        boolean activo) {
}
