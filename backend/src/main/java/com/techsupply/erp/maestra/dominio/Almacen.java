package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "almacenes")
public class Almacen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String codigo;
    private String nombre;
    private String ubicacion;
    private Integer capacidad;
    private boolean activo;

    protected Almacen() {
    }

    public Almacen(Long id) {
        this.id = id;
    }

    public Almacen(String codigo, String nombre, Integer capacidad) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()
                || capacidad == null || capacidad <= 0) {
            throw new IllegalArgumentException("Datos de almacén incompletos o inválidos");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.activo = true;
    }

    public void actualizarDatos(String codigo, String nombre, Integer capacidad) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()
                || capacidad == null || capacidad <= 0) {
            throw new IllegalArgumentException("Datos de almacén incompletos o inválidos");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.capacidad = capacidad;
    }

    public void actualizarDatos(String codigo, String nombre, String ubicacion, Integer capacidad) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()
                || capacidad == null || capacidad <= 0) {
            throw new IllegalArgumentException("Datos de almacén incompletos o inválidos");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.capacidad = capacidad;
    }

    public void darDeBaja() {
        activo = false;
    }

    public Long getId() {
        return id;
    }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getUbicacion() { return ubicacion; }
    public Integer getCapacidad() { return capacidad; }
    public boolean isActivo() { return activo; }
}
