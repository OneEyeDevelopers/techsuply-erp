package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "historial_precios_proveedor")
public class HistorialPrecioProveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal precio;
    private Instant fecha;
    @ManyToOne(optional = false)
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    protected HistorialPrecioProveedor() {
    }

    HistorialPrecioProveedor(Proveedor proveedor, Producto producto, BigDecimal precio, Instant fecha) {
        this.proveedor = proveedor;
        this.producto = producto;
        this.precio = precio;
        this.fecha = fecha;
    }

    public BigDecimal getPrecio() { return precio; }
    public Instant getFecha() { return fecha; }
}
