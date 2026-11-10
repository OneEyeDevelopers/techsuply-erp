package com.techsupply.erp.ventas.dominio;

import com.techsupply.erp.maestra.dominio.Empleado;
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
@Table(name = "comisiones_vendedor")
public class ComisionVendedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal porcentaje;
    private LocalDate vigenteDesde;
    private LocalDate vigenteHasta;
    @ManyToOne(optional = false)
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;

    protected ComisionVendedor() {
    }

    public ComisionVendedor(Empleado empleado, BigDecimal porcentaje, LocalDate vigenteDesde,
            LocalDate vigenteHasta) {
        if (empleado == null || porcentaje == null || porcentaje.signum() < 0
                || porcentaje.compareTo(BigDecimal.valueOf(100)) > 0 || vigenteDesde == null
                || (vigenteHasta != null && !vigenteHasta.isAfter(vigenteDesde))) {
            throw new IllegalArgumentException("Datos de comisión inválidos");
        }
        this.empleado = empleado;
        this.porcentaje = porcentaje;
        this.vigenteDesde = vigenteDesde;
        this.vigenteHasta = vigenteHasta;
    }

    public boolean estaVigente(LocalDate fecha) {
        return !fecha.isBefore(vigenteDesde)
                && (vigenteHasta == null || fecha.isBefore(vigenteHasta));
    }
}
