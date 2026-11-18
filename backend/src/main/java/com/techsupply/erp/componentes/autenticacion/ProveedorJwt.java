package com.techsupply.erp.componentes.autenticacion;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ProveedorJwt {

    private static final Duration VIGENCIA = Duration.ofMinutes(15);
    private final SecretKey clave;

    public ProveedorJwt(@Value("${security.jwt.secret:techsupply-erp-secret-key-please-change-2026}") String secret) {
        if (secret.length() < 32) {
            throw new IllegalArgumentException("security.jwt.secret debe tener al menos 32 caracteres");
        }
        clave = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String emitir(String subject, Map<String, Object> claims) {
        Instant ahora = Instant.now();
        return Jwts.builder().claims(claims).subject(subject)
                .issuedAt(Date.from(ahora)).expiration(Date.from(ahora.plus(VIGENCIA)))
                .signWith(clave).compact();
    }

    public Claims validar(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("El token es obligatorio");
        }
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }

    public long getExpiresInSeconds() {
        return VIGENCIA.getSeconds();
    }
}
