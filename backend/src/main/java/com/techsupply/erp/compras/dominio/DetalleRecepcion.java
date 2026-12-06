package com.techsupply.erp.compras.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "detalles_recepcion")
public class DetalleRecepcion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int cantidad;
    private BigDecimal precioUnitarioRecibido;
    @Enumerated(EnumType.STRING)
    private EstadoCalidad estadoCalidad;
    private String motivoRechazo;
    @ManyToOne(optional = false)
    @JoinColumn(name = "recepcion_id")
    private Recepcion recepcion;
    @ManyToOne(optional = false)
    @JoinColumn(name = "detalle_oc_id")
    private DetalleOC detalleOC;

    protected DetalleRecepcion() {}

    public DetalleRecepcion(DetalleOC detalleOC, int cantidad, BigDecimal precioUnitarioRecibido,
            EstadoCalidad estadoCalidad, String motivoRechazo) {
        if (detalleOC == null || cantidad <= 0 || cantidad > detalleOC.getCantidad()
                || precioUnitarioRecibido == null || precioUnitarioRecibido.signum() < 0
                || estadoCalidad == null
                || (estadoCalidad == EstadoCalidad.RECHAZADA
                    && (motivoRechazo == null || motivoRechazo.isBlank()))) {
            throw new IllegalArgumentException("Datos de detalle de recepción inválidos");
        }
        this.detalleOC = detalleOC;
        this.cantidad = cantidad;
        this.precioUnitarioRecibido = precioUnitarioRecibido;
        this.estadoCalidad = estadoCalidad;
        this.motivoRechazo = motivoRechazo;
    }

    void asignarRecepcion(Recepcion recepcion) { this.recepcion = recepcion; }
    public Long getId() { return id; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitarioRecibido() { return precioUnitarioRecibido; }
    public EstadoCalidad getEstadoCalidad() { return estadoCalidad; }
    public String getMotivoRechazo() { return motivoRechazo; }
    public DetalleOC getDetalleOC() { return detalleOC; }
    public Recepcion getRecepcion() { return recepcion; }
}
