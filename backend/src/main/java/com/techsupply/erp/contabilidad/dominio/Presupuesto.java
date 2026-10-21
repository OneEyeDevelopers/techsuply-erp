package com.techsupply.erp.contabilidad.dominio;

import com.techsupply.erp.maestra.dominio.Departamento;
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
@Table(name = "presupuestos")
public class Presupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int anio;
    private int mes;
    private BigDecimal monto;
    @ManyToOne(optional = false)
    @JoinColumn(name = "cuenta_contable_id")
    private CuentaContable cuenta;
    @ManyToOne(optional = false)
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;

    protected Presupuesto() {
    }

    public Presupuesto(int anio, int mes, BigDecimal monto, CuentaContable cuenta,
            Departamento departamento) {
        if (anio < 1 || mes < 1 || mes > 12 || monto == null || monto.signum() < 0
                || cuenta == null || departamento == null) {
            throw new IllegalArgumentException("Datos de presupuesto inválidos");
        }
        this.anio = anio;
        this.mes = mes;
        this.monto = monto;
        this.cuenta = cuenta;
        this.departamento = departamento;
    }

    public BigDecimal porcentajeEjercido(BigDecimal real, BigDecimal comprometido) {
        if (real == null || comprometido == null || real.signum() < 0 || comprometido.signum() < 0) {
            throw new IllegalArgumentException("Real y comprometido deben ser no negativos");
        }
        if (monto.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return real.add(comprometido)
                .multiply(BigDecimal.valueOf(100))
                .divide(monto, 6, RoundingMode.HALF_UP);
    }
}
