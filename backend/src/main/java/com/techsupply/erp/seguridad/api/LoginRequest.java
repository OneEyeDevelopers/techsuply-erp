package com.techsupply.erp.seguridad.api;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "LoginRequest", description = "Credenciales de acceso")
public record LoginRequest(
        @Schema(description = "Nombre de usuario", example = "victor_admin") String username,
        @Schema(description = "Contraseña", example = "password123") String password) {
}
