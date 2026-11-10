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

    BigDecimal subtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad))
                .multiply(BigDecimal.ONE.subtract(descuentoPct.movePointLeft(2)));
    }

    void asignarCotizacion(Cotizacion cotizacion) {
        this.cotizacion = cotizacion;
    }

    DetalleOV aOrden() {
        return new DetalleOV(producto, cantidad, precioUnitario, descuentoPct, tasaIva);
    }
}
