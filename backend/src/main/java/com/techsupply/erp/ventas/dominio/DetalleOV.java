package com.techsupply.erp.ventas.dominio;

import com.techsupply.erp.maestra.dominio.Producto;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "detalles_ov")
public class DetalleOV {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal descuentoPct;
    private BigDecimal tasaIva;
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;
    @ManyToOne(optional = false)
    @JoinColumn(name = "orden_venta_id")
    private OrdenVenta ordenVenta;

    protected DetalleOV() {
    }

    public DetalleOV(Producto producto, int cantidad, BigDecimal precioUnitario,
            BigDecimal descuentoPct, BigDecimal tasaIva) {
        if (producto == null || cantidad <= 0 || precioUnitario == null
                || precioUnitario.signum() < 0 || descuentoPct == null || descuentoPct.signum() < 0
                || descuentoPct.compareTo(BigDecimal.valueOf(100)) > 0 || tasaIva == null
                || tasaIva.signum() < 0 || tasaIva.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Datos de detalle de orden de venta inválidos");
        }
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.descuentoPct = descuentoPct;
        this.tasaIva = tasaIva;
    }

    public BigDecimal subtotal() {
        BigDecimal bruto = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        return bruto.multiply(BigDecimal.ONE.subtract(descuentoPct.movePointLeft(2)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal importeIva() {
        return subtotal().multiply(tasaIva).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    void asignarOrdenVenta(OrdenVenta ordenVenta) {
        this.ordenVenta = ordenVenta;
    }

    public Long getId() { return id; }
    public BigDecimal getDescuentoPct() { return descuentoPct; }
    public BigDecimal getTasaIva() { return tasaIva; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public Producto getProducto() { return producto; }
}
