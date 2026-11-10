package com.techsupply.erp.contabilidad.nomina.dominio;

import com.techsupply.erp.maestra.dominio.Empleado;
import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "vacaciones")
public class Vacaciones {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private int dias;
    @Enumerated(EnumType.STRING)
    private EstadoVacaciones estado;
    private String motivo;
    @ManyToOne(optional = false)
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;
    @ManyToOne(optional = false)
    @JoinColumn(name = "registrada_por_usuario_id")
    private Usuario registradaPor;

    protected Vacaciones() {
    }

    public Vacaciones(Empleado empleado, LocalDate fechaInicio, LocalDate fechaFin, int dias,
            String motivo, Usuario registradaPor) {
        if (empleado == null || fechaInicio == null || fechaFin == null
                || fechaFin.isBefore(fechaInicio) || dias <= 0 || registradaPor == null) {
            throw new IllegalArgumentException("Datos de vacaciones inválidos");
        }
        this.empleado = empleado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.dias = dias;
        this.motivo = motivo;
        this.registradaPor = registradaPor;
        this.estado = EstadoVacaciones.SOLICITADA;
    }

    public void aprobar() {
        if (estado != EstadoVacaciones.SOLICITADA) {
            throw new IllegalStateException("La solicitud de vacaciones ya fue resuelta");
        }
        estado = EstadoVacaciones.APROBADA;
    }

    public EstadoVacaciones getEstado() { return estado; }
}
