package com.techsupply.erp.ventas.dominio;

import jakarta.persistence.Column;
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
import java.time.LocalDate;

@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "factura_id")
    private Factura factura;
    private BigDecimal monto;
    private LocalDate fecha;
    @Enumerated(EnumType.STRING)
    private MedioPago medio;
    private String referencia;
    @Column(name = "registrado_por_usuario_id", nullable = false)
    private Long registradoPorUsuarioId;

    protected Pago() {
    }

    public Pago(Long id) {
        this.id = id;
    }

    public Pago(Factura factura, BigDecimal monto, LocalDate fecha, MedioPago medio, String referencia) {
        this(factura, monto, fecha, medio, referencia, 1L);
    }

    public Pago(Factura factura, BigDecimal monto, LocalDate fecha, MedioPago medio,
            String referencia, Long registradoPorUsuarioId) {
        if (factura == null || monto == null || monto.signum() <= 0 || fecha == null
                || medio == null || registradoPorUsuarioId == null) {
            throw new IllegalArgumentException("Datos de pago inválidos");
        }
        this.factura = factura;
        this.monto = monto;
        this.fecha = fecha;
        this.medio = medio;
        this.referencia = referencia;
        this.registradoPorUsuarioId = registradoPorUsuarioId;
    }

    public Long getId() { return id; }
    public BigDecimal getMonto() { return monto; }
    public Factura getFactura() { return factura; }
    public LocalDate getFecha() { return fecha; }
    public MedioPago getMedio() { return medio; }
    public String getReferencia() { return referencia; }
    public Long getRegistradoPorUsuarioId() { return registradoPorUsuarioId; }
}
