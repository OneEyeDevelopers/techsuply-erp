package com.techsupply.erp.ventas.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "detalles_remision")
public class DetalleRemision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int cantidad;
    private BigDecimal costoUnitario;
    @ManyToOne(optional = false)
    @JoinColumn(name = "remision_id")
    private Remision remision;
    @ManyToOne(optional = false)
    @JoinColumn(name = "detalle_ov_id")
    private DetalleOV detalleOV;

    protected DetalleRemision() {
    }

    public DetalleRemision(DetalleOV detalleOV, int cantidad, BigDecimal costoUnitario) {
        if (detalleOV == null || cantidad <= 0 || costoUnitario == null || costoUnitario.signum() < 0
                || cantidad > detalleOV.getCantidad()) {
            throw new IllegalArgumentException("Datos de detalle de remisión inválidos");
        }
        this.detalleOV = detalleOV;
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario;
    }

    void asignarRemision(Remision remision) { this.remision = remision; }

    public Long getId() { return id; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public DetalleOV getDetalleOV() { return detalleOV; }
}
