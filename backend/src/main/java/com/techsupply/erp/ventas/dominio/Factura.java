package com.techsupply.erp.ventas.dominio;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "facturas")
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false)
    @JoinColumn(name = "remision_id", unique = true)
    private Remision remision;
    private String numero;
    private LocalDate fecha;
    private LocalDate fechaVencimiento;
    private BigDecimal montoBase;
    private BigDecimal impuestos;
    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pago> pagos = new ArrayList<>();

    protected Factura() {
    }

    public Factura(Long id) {
        this.id = id;
    }

    public Factura(String numero, Remision remision, LocalDate fecha, LocalDate fechaVencimiento,
            BigDecimal montoBase, BigDecimal impuestos) {
        if (numero == null || numero.isBlank() || remision == null || fecha == null
                || fechaVencimiento == null || fechaVencimiento.isBefore(fecha)
                || montoBase == null || montoBase.signum() < 0 || impuestos == null
                || impuestos.signum() < 0) {
            throw new IllegalArgumentException("Datos de factura incompletos o inválidos");
        }
        this.numero = numero;
        this.remision = remision;
        this.fecha = fecha;
        this.fechaVencimiento = fechaVencimiento;
        this.montoBase = montoBase;
        this.impuestos = impuestos;
    }

    public Long getId() { return id; }

    public BigDecimal total() { return montoBase.add(impuestos); }

    public BigDecimal saldo() {
        return total().subtract(pagos.stream().map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add)).max(BigDecimal.ZERO);
    }

    public EstadoFactura estado() {
        if (saldo().signum() == 0) {
            return EstadoFactura.PAGADA;
        }
        if (pagos.isEmpty()) {
            return fechaVencimiento.isBefore(LocalDate.now()) ? EstadoFactura.VENCIDA : EstadoFactura.EMITIDA;
        }
        return EstadoFactura.PARCIAL;
    }

    public void registrarPago(Pago pago) {
        if (pago == null || pago.getMonto().compareTo(saldo()) > 0) {
            throw new IllegalArgumentException("El pago excede el saldo de la factura");
        }
        pagos.add(pago);
    }

    public Remision getRemision() { return remision; }
    public String getNumero() { return numero; }
    public LocalDate getFecha() { return fecha; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public BigDecimal getMontoBase() { return montoBase; }
    public BigDecimal getImpuestos() { return impuestos; }
}
