package com.techsupply.erp.seguridad.rest;

import com.techsupply.erp.componentes.autenticacion.ServicioSesiones;
import com.techsupply.erp.seguridad.api.LoginRequest;
import com.techsupply.erp.seguridad.api.RefreshRequest;
import com.techsupply.erp.seguridad.api.TokenResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Inicio de sesión, renovación y cierre de sesión")
public class AuthController {

    private final ServicioSesiones sesiones;

    public AuthController(ServicioSesiones sesiones) {
        this.sesiones = sesiones;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica al usuario y genera tokens de acceso y renovación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Autenticación exitosa"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "Credenciales inválidas")
    })
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        if (request == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            ServicioSesiones.SesionAutenticada sesion =
                    sesiones.autenticar(request.username(), request.password());
            return ResponseEntity.ok(aRespuesta(sesion));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar token", description = "Valida el refresh token y genera una nueva sesión")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Token renovado"),
        @ApiResponse(responseCode = "400", description = "Refresh token ausente"),
        @ApiResponse(responseCode = "401", description = "Refresh token inválido")
    })
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
        try {
            ServicioSesiones.SesionAutenticada sesion =
                    sesiones.refrescar(request == null ? null : request.refreshToken());
            return ResponseEntity.ok(aRespuesta(sesion));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesión", description = "Revoca el refresh token proporcionado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sesión cerrada"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida"),
        @ApiResponse(responseCode = "401", description = "Token inválido")
    })
    public ResponseEntity<Void> logout(@RequestBody RefreshRequest request) {
        sesiones.cerrarSesion(request == null ? null : request.refreshToken());
        return ResponseEntity.ok().build();
    }

    private static TokenResponse aRespuesta(
            ServicioSesiones.SesionAutenticada sesion) {
        return new TokenResponse(
                sesion.accessToken(),
                sesion.refreshToken(),
                "Bearer",
                sesion.expiresIn());
    }
}
