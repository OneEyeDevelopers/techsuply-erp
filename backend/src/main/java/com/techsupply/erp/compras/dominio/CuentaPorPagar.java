package com.techsupply.erp.compras.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cuentas_por_pagar")
public class CuentaPorPagar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal monto;
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;
    @Enumerated(EnumType.STRING)
    private EstadoCuentaPorPagar estado;
    @OneToOne(optional = false)
    @JoinColumn(name = "recepcion_id", unique = true)
    private Recepcion recepcion;
    @OneToMany(mappedBy = "cuentaPorPagar", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true)
    private List<PagoProveedor> pagos = new ArrayList<>();

    protected CuentaPorPagar() {
    }

    public CuentaPorPagar(Long id) { this.id = id; }

    public CuentaPorPagar(BigDecimal monto, LocalDate fechaEmision, LocalDate fechaVencimiento,
            Recepcion recepcion) {
        if (monto == null || monto.signum() <= 0 || fechaEmision == null || fechaVencimiento == null
                || fechaVencimiento.isBefore(fechaEmision) || recepcion == null) {
            throw new IllegalArgumentException("Datos de cuenta por pagar inválidos");
        }
        this.monto = monto;
        this.fechaEmision = fechaEmision;
        this.fechaVencimiento = fechaVencimiento;
        this.recepcion = recepcion;
        this.estado = EstadoCuentaPorPagar.PENDIENTE;
    }

    public void registrarPago(PagoProveedor pago) {
        if (pago == null) {
            throw new IllegalArgumentException("El pago es obligatorio");
        }
        pago.asignarCuenta(this);
        pagos.add(pago);
    }

    public BigDecimal saldo() {
        return monto.subtract(pagos.stream().map(PagoProveedor::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add)).max(BigDecimal.ZERO);
    }

    public EstadoCuentaPorPagar estado() {
        BigDecimal pagado = monto.subtract(saldo());
        return pagado.signum() == 0 ? EstadoCuentaPorPagar.PENDIENTE
                : saldo().signum() == 0 ? EstadoCuentaPorPagar.PAGADA : EstadoCuentaPorPagar.PARCIAL;
    }

    public Long getId() { return id; }
}
