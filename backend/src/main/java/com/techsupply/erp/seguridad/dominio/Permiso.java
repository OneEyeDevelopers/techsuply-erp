package com.techsupply.erp.seguridad.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "permisos")
public class Permiso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String area;
    @Enumerated(EnumType.STRING)
    private AccionPermiso accion;
    private String descripcion;

    protected Permiso() {
    }

    public Permiso(String area, AccionPermiso accion, String descripcion) {
        if (area == null || area.isBlank() || accion == null) {
            throw new IllegalArgumentException("area y accion son obligatorios");
        }
        this.area = area;
        this.accion = accion;
        this.descripcion = descripcion;
    }

    public Long getId() { return id; }
    public String getArea() { return area; }
    public AccionPermiso getAccion() { return accion; }
    public String getDescripcion() { return descripcion; }
}
