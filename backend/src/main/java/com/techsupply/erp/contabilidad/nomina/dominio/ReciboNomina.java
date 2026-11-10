package com.techsupply.erp.contabilidad.nomina.dominio;

import com.techsupply.erp.maestra.dominio.Departamento;
import com.techsupply.erp.maestra.dominio.Empleado;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "recibos_nomina")
public class ReciboNomina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int diasPeriodo;
    private int faltas;
    private BigDecimal salarioDiario;
    private BigDecimal percepcionesBrutas;
    private BigDecimal descuentoFaltas;
    private BigDecimal retencion;
    @ManyToOne(optional = false)
    @JoinColumn(name = "periodo_nomina_id")
    private PeriodoNomina periodo;
    @ManyToOne(optional = false)
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;
    @ManyToOne(optional = false)
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;

    protected ReciboNomina() {
    }

    public ReciboNomina(Long id) { this.id = id; }

    public ReciboNomina(PeriodoNomina periodo, Empleado empleado, Departamento departamento,
            int diasPeriodo, int faltas, BigDecimal salarioDiario,
            BigDecimal percepcionesBrutas, BigDecimal descuentoFaltas, BigDecimal retencion) {
        if (periodo == null || empleado == null || departamento == null || diasPeriodo <= 0
                || faltas < 0 || faltas > diasPeriodo || salarioDiario == null
                || percepcionesBrutas == null || descuentoFaltas == null || retencion == null
                || salarioDiario.signum() < 0 || percepcionesBrutas.signum() < 0
                || descuentoFaltas.signum() < 0 || retencion.signum() < 0) {
            throw new IllegalArgumentException("Datos de recibo de nómina inválidos");
        }
        this.periodo = periodo;
        this.empleado = empleado;
        this.departamento = departamento;
        this.diasPeriodo = diasPeriodo;
        this.faltas = faltas;
        this.salarioDiario = salarioDiario;
        this.percepcionesBrutas = percepcionesBrutas;
        this.descuentoFaltas = descuentoFaltas;
        this.retencion = retencion;
    }

    public BigDecimal neto() {
        return percepcionesBrutas.subtract(descuentoFaltas).subtract(retencion);
    }

    public Long getId() { return id; }
}
