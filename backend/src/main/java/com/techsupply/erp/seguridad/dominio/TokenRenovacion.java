package com.techsupply.erp.seguridad.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.time.Duration;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

@Entity
@Table(name = "tokens_renovacion")
public class TokenRenovacion {

    private static final Duration VIGENCIA = Duration.ofDays(30);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "token_hash")
    private String tokenHash;
    @Column(name = "emitido_en")
    private Instant emitidoEn;
    @Column(name = "vence_en")
    private Instant venceEn;
    @Column(name = "revocado_en")
    private Instant revocadoEn;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    protected TokenRenovacion() {
    }

    public TokenRenovacion(String tokenHash, Instant emitidoEn, Instant venceEn, Usuario usuario) {
        if (tokenHash == null || tokenHash.isBlank() || emitidoEn == null || venceEn == null) {
            throw new IllegalArgumentException("Datos del token de renovación incompletos");
        }
        if (!venceEn.isAfter(emitidoEn)) {
            throw new IllegalArgumentException("venceEn debe ser posterior a emitidoEn");
        }
        this.tokenHash = tokenHash;
        this.emitidoEn = emitidoEn;
        this.venceEn = venceEn;
        this.usuario = usuario;
    }

    public TokenRenovacion rotar() {
        revocar();
        Instant ahora = Instant.now();
        return new TokenRenovacion(nuevoHash(), ahora, ahora.plus(VIGENCIA), usuario);
    }

    private static String nuevoHash() {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(UUID.randomUUID().toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hash = new StringBuilder(digest.length * 2);
            for (byte byteValue : digest) {
                hash.append("%02x".formatted(byteValue));
            }
            return hash.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 no está disponible", exception);
        }
    }

    public void revocar() {
        if (revocadoEn == null) {
            revocadoEn = Instant.now();
        }
    }

    public boolean esValido(Instant ahora) {
        return revocadoEn == null && venceEn.isAfter(ahora);
    }

    public String getTokenHash() { return tokenHash; }
    public Instant getEmitidoEn() { return emitidoEn; }
    public Instant getVenceEn() { return venceEn; }
    public Instant getRevocadoEn() { return revocadoEn; }
    public Usuario getUsuario() { return usuario; }
}
