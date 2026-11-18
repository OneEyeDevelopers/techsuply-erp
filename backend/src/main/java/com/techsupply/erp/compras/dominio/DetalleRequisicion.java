package com.techsupply.erp.compras.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "detalles_requisicion")
public class DetalleRequisicion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int cantidad;
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @ManyToOne(optional = false)
    @JoinColumn(name = "requisicion_id")
    private Requisicion requisicion;

    protected DetalleRequisicion() {}

    public DetalleRequisicion(Long productoId, int cantidad) {
        if (productoId == null || cantidad <= 0) {
            throw new IllegalArgumentException("Datos de detalle de requisición inválidos");
        }
        this.productoId = productoId;
        this.cantidad = cantidad;
    }

    void asignarRequisicion(Requisicion requisicion) {
        if (requisicion == null) {
            throw new IllegalArgumentException("La requisición es obligatoria");
        }
        this.requisicion = requisicion;
    }
    public int getCantidad() { return cantidad; }
    public Long getProductoId() { return productoId; }
}
