package com.techsupply.erp.seguridad.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.time.Instant;

@Entity
@Table(name = "tokens_recuperacion")
public class TokenRecuperacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "token_hash")
    private String tokenHash;
    @Column(name = "emitido_en")
    private Instant emitidoEn;
    @Column(name = "vence_en")
    private Instant venceEn;
    @Column(name = "usado_en")
    private Instant usadoEn;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    protected TokenRecuperacion() {
    }

    public TokenRecuperacion(String tokenHash, Instant emitidoEn, Instant venceEn, Usuario usuario) {
        if (tokenHash == null || tokenHash.isBlank() || emitidoEn == null || venceEn == null
                || !venceEn.isAfter(emitidoEn)) {
            throw new IllegalArgumentException("Datos del token de recuperación inválidos");
        }
        this.tokenHash = tokenHash;
        this.emitidoEn = emitidoEn;
        this.venceEn = venceEn;
        this.usuario = usuario;
    }

    public boolean esValido(Instant ahora) {
        return usadoEn == null && venceEn.isAfter(ahora);
    }

    public void marcarUsado() {
        if (usadoEn != null) {
            throw new IllegalStateException("El token de recuperación ya fue usado");
        }
        usadoEn = Instant.now();
    }

    public String getTokenHash() { return tokenHash; }
    public Instant getEmitidoEn() { return emitidoEn; }
    public Instant getVenceEn() { return venceEn; }
    public Instant getUsadoEn() { return usadoEn; }
    public Usuario getUsuario() { return usuario; }
}
