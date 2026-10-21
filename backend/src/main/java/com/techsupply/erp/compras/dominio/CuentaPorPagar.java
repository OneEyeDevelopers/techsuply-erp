package com.techsupply.erp.compras.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cuentas_por_pagar")
public class CuentaPorPagar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal monto;
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;
    @OneToOne(optional = false)
    @JoinColumn(name = "recepcion_id", unique = true)
    private Recepcion recepcion;

    protected CuentaPorPagar() {
    }

    public CuentaPorPagar(Long id) { this.id = id; }

    public Long getId() { return id; }
}
