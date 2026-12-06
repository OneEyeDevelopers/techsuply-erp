package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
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
    @Column(name = "orden_compra_id")
    private Long ordenCompraId;
    @Column(name = "recepcion_id")
    private Long recepcionId;

    protected HistorialPrecioProveedor() {
    }

    public HistorialPrecioProveedor(Proveedor proveedor, Producto producto, BigDecimal precio,
            Instant fecha, Long ordenCompraId) {
        this.proveedor = proveedor;
        this.producto = producto;
        this.precio = precio;
        this.fecha = fecha;
        this.ordenCompraId = ordenCompraId;
    }

    public Long getId() { return id; }
    public BigDecimal getPrecio() { return precio; }
    public Instant getFecha() { return fecha; }
    public Proveedor getProveedor() { return proveedor; }
    public Producto getProducto() { return producto; }
}
