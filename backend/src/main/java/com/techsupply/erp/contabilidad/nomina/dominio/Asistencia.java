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
@Table(name = "asistencias")
public class Asistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate fecha;
    @Enumerated(EnumType.STRING)
    private TipoAsistencia tipo;
    @ManyToOne(optional = false)
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;
    @ManyToOne(optional = false)
    @JoinColumn(name = "registrada_por_usuario_id")
    private Usuario registradaPor;

    protected Asistencia() {
    }

    public Asistencia(Empleado empleado, LocalDate fecha, TipoAsistencia tipo, Usuario registradaPor) {
        if (empleado == null || fecha == null || tipo == null || registradaPor == null) {
            throw new IllegalArgumentException("Datos de asistencia incompletos");
        }
        this.empleado = empleado;
        this.fecha = fecha;
        this.tipo = tipo;
        this.registradaPor = registradaPor;
    }

    public LocalDate getFecha() { return fecha; }
    public TipoAsistencia getTipo() { return tipo; }
}
