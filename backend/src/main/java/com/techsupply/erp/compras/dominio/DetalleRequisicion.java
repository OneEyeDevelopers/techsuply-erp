package com.techsupply.erp.compras.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
    @Column(name = "requisicion_id", nullable = false)
    private Long requisicionId;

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
        this.requisicionId = requisicion.getId();
    }
    public int getCantidad() { return cantidad; }
    public Long getProductoId() { return productoId; }
}
