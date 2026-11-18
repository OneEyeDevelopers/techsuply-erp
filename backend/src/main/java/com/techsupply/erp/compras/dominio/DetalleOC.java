package com.techsupply.erp.compras.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "detalles_oc")
public class DetalleOC {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal tasaIva;
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @ManyToOne(optional = false)
    @JoinColumn(name = "orden_compra_id")
    private OrdenCompra ordenCompra;

    protected DetalleOC() {}

    public DetalleOC(Long productoId, int cantidad, BigDecimal precioUnitario, BigDecimal tasaIva) {
        if (productoId == null || cantidad <= 0 || precioUnitario == null || precioUnitario.signum() < 0
                || tasaIva == null || tasaIva.signum() < 0
                || tasaIva.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Datos de detalle de orden de compra inválidos");
        }
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.tasaIva = tasaIva;
    }

    public BigDecimal subtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal subtotal(int cantidad) {
        if (cantidad <= 0 || cantidad > this.cantidad) {
            throw new IllegalArgumentException("La cantidad recibida es inválida");
        }
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal importeIva() {
        return subtotal().multiply(tasaIva).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal importeIva(int cantidad) {
        return subtotal(cantidad).multiply(tasaIva).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public int cantidadPendiente() {
        int recibida = 0;
        if (ordenCompra != null) {
            for (Recepcion recepcion : ordenCompra.getRecepciones()) {
                for (DetalleRecepcion detalle : recepcion.getDetalles()) {
                    if (detalle.getDetalleOC() == this && detalle.getEstadoCalidad() == EstadoCalidad.ACEPTADA) {
                        recibida += detalle.getCantidad();
                    }
                }
            }
        }
        return Math.max(0, cantidad - recibida);
    }

    void asignarOrdenCompra(OrdenCompra ordenCompra) { this.ordenCompra = ordenCompra; }
    public Long getId() { return id; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getTasaIva() { return tasaIva; }
    public Long getProductoId() { return productoId; }
}
