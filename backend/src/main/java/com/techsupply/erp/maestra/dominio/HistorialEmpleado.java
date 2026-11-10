package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "historial_empleado")
public class HistorialEmpleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String puesto;
    private String tipoContrato;
    @Convert(converter = SalarioCifradoConverter.class)
    private BigDecimal salarioMensual;
    private LocalDate vigenteDesde;
    private LocalDate vigenteHasta;
    @ManyToOne(optional = false)
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;
    @ManyToOne(optional = false)
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;

    protected HistorialEmpleado() {
    }

    public HistorialEmpleado(Empleado empleado, Departamento departamento, String puesto,
            String tipoContrato, BigDecimal salarioMensual, LocalDate vigenteDesde,
            LocalDate vigenteHasta) {
        if (empleado == null || departamento == null || puesto == null || puesto.isBlank()
                || tipoContrato == null || tipoContrato.isBlank() || salarioMensual == null
                || salarioMensual.signum() < 0 || vigenteDesde == null
                || (vigenteHasta != null && !vigenteHasta.isAfter(vigenteDesde))) {
            throw new IllegalArgumentException("Datos de historial laboral inválidos");
        }
        this.empleado = empleado;
        this.departamento = departamento;
        this.puesto = puesto;
        this.tipoContrato = tipoContrato;
        this.salarioMensual = salarioMensual;
        this.vigenteDesde = vigenteDesde;
        this.vigenteHasta = vigenteHasta;
    }

    public boolean estaVigente() {
        LocalDate hoy = LocalDate.now();
        return !hoy.isBefore(vigenteDesde)
                && (vigenteHasta == null || hoy.isBefore(vigenteHasta));
    }

    public BigDecimal getSalarioMensual() { return salarioMensual; }
}
