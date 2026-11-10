package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "empleados")
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numeroEmpleado;
    private String nombre;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String telefono;
    private String correo;
    private String direccion;
    private LocalDate fechaIngreso;
    private boolean activo;
    @OneToMany(mappedBy = "empleado")
    private List<HistorialEmpleado> historial = new ArrayList<>();

    protected Empleado() {
    }

    public Empleado(Long id) {
        this.id = id;
    }

    public Empleado(String numeroEmpleado, String nombre, String apellidos, LocalDate fechaIngreso) {
        if (numeroEmpleado == null || numeroEmpleado.isBlank() || nombre == null || nombre.isBlank()
                || apellidos == null || apellidos.isBlank() || fechaIngreso == null) {
            throw new IllegalArgumentException("Datos de empleado incompletos");
        }
        this.numeroEmpleado = numeroEmpleado;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaIngreso = fechaIngreso;
        this.activo = true;
    }

    public int antiguedadEnAnios() {
        if (fechaIngreso == null) {
            throw new IllegalStateException("La fecha de ingreso es obligatoria");
        }
        return Period.between(fechaIngreso, LocalDate.now()).getYears();
    }

    public Long getId() {
        return id;
    }
}
