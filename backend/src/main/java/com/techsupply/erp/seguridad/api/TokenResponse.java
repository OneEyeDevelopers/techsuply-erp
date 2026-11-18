package com.techsupply.erp.seguridad.api;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "TokenResponse", description = "Tokens emitidos al autenticar")
public record TokenResponse(
        @Schema(description = "JWT de acceso") String accessToken,
        @Schema(description = "Token de renovación") String refreshToken,
        @Schema(description = "Tipo de token", example = "Bearer") String tokenType,
        @Schema(description = "Duración del access token en segundos", example = "900") long expiresIn) {
}
