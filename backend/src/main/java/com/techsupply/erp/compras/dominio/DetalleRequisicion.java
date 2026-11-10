package com.techsupply.erp.compras.dominio;

import com.techsupply.erp.maestra.dominio.Producto;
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
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;
    @ManyToOne(optional = false)
    @JoinColumn(name = "requisicion_id")
    private Requisicion requisicion;

    protected DetalleRequisicion() {}

    public DetalleRequisicion(Producto producto, int cantidad) {
        if (producto == null || cantidad <= 0) {
            throw new IllegalArgumentException("Datos de detalle de requisición inválidos");
        }
        this.producto = producto;
        this.cantidad = cantidad;
    }

    void asignarRequisicion(Requisicion requisicion) { this.requisicion = requisicion; }
    public int getCantidad() { return cantidad; }
    public Producto getProducto() { return producto; }
}
