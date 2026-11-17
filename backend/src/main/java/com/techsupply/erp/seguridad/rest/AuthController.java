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

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final ServicioSesiones sesiones;

    public AuthController(ServicioSesiones sesiones) {
        this.sesiones = sesiones;
    }

    @PostMapping("/login")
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
