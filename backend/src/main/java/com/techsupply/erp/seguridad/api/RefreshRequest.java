package com.techsupply.erp.seguridad.api;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "RefreshRequest", description = "Solicitud de renovación de sesión")
public record RefreshRequest(
        @Schema(description = "Token de renovación", example = "d95a3f85-4e1e-4f8a-a7c2-64c5f32b7c21")
        String refreshToken) {
}
