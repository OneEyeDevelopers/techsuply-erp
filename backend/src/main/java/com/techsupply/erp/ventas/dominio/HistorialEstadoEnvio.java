package com.techsupply.erp.ventas.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "historial_estados_envio")
public class HistorialEstadoEnvio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private EstadoEnvio estado;
    private Instant fecha;
    @ManyToOne(optional = false)
    @JoinColumn(name = "envio_id")
    private Envio envio;

    protected HistorialEstadoEnvio() {
    }

    HistorialEstadoEnvio(Envio envio, EstadoEnvio estado, Instant fecha) {
        this.envio = envio;
        this.estado = estado;
        this.fecha = fecha;
    }
}
