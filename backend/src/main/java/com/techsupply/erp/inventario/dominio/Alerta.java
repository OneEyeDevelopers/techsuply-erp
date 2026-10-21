package com.techsupply.erp.inventario.dominio;

import com.techsupply.erp.maestra.dominio.Producto;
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
@Table(name = "alertas")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private TipoAlerta tipo;
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;
    @Enumerated(EnumType.STRING)
    private EstadoAlerta estado;
    private Instant fechaGeneracion;
    private Instant fechaResolucion;

    protected Alerta() {
    }

    public Alerta(TipoAlerta tipo, Producto producto, Instant fechaGeneracion) {
        if (tipo == null || producto == null || fechaGeneracion == null) {
            throw new IllegalArgumentException("Datos de alerta incompletos");
        }
        this.tipo = tipo;
        this.producto = producto;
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
}
