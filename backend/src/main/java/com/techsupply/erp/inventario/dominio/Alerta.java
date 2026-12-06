package com.techsupply.erp.inventario.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "alertas")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private TipoAlerta tipo;
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @Enumerated(EnumType.STRING)
    private EstadoAlerta estado;
    private Instant fechaGeneracion;
    private Instant fechaResolucion;

    protected Alerta() {
    }

    public Alerta(TipoAlerta tipo, Long productoId, Instant fechaGeneracion) {
        if (tipo == null || productoId == null || fechaGeneracion == null) {
            throw new IllegalArgumentException("Datos de alerta incompletos");
        }
        this.tipo = tipo;
        this.productoId = productoId;
        this.fechaGeneracion = fechaGeneracion;
        this.estado = EstadoAlerta.ACTIVA;
    }

    public void resolver() {
        if (estado != EstadoAlerta.ACTIVA) {
            throw new IllegalStateException("La alerta ya fue resuelta");
        }
        estado = EstadoAlerta.RESUELTA;
        fechaResolucion = Instant.now();
    }

    public EstadoAlerta getEstado() { return estado; }
    public Instant getFechaResolucion() { return fechaResolucion; }
    public Long getId() { return id; }
    public TipoAlerta getTipo() { return tipo; }
    public Long getProductoId() { return productoId; }
    public Instant getFechaGeneracion() { return fechaGeneracion; }
}
