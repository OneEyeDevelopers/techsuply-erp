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
@Table(name = "detalles_cotizacion")
public class DetalleCotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal descuentoPct;
    private BigDecimal tasaIva;
    @ManyToOne(optional = false)
    @JoinColumn(name = "cotizacion_id")
    private Cotizacion cotizacion;
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    protected DetalleCotizacion() {
    }

    public DetalleCotizacion(Producto producto, int cantidad, BigDecimal precioUnitario,
            BigDecimal descuentoPct, BigDecimal tasaIva) {
        if (producto == null || cantidad <= 0 || precioUnitario == null || precioUnitario.signum() < 0
                || descuentoPct == null || descuentoPct.signum() < 0
                || descuentoPct.compareTo(BigDecimal.valueOf(100)) > 0 || tasaIva == null
                || tasaIva.signum() < 0 || tasaIva.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Datos de detalle de cotización inválidos");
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

    void asignarCotizacion(Cotizacion cotizacion) {
        this.cotizacion = cotizacion;
    }

    DetalleOV aOrden() {
        return new DetalleOV(producto, cantidad, precioUnitario, descuentoPct, tasaIva);
    }

    public Long getId() { return id; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getDescuentoPct() { return descuentoPct; }
    public BigDecimal getTasaIva() { return tasaIva; }
    public Producto getProducto() { return producto; }
}
