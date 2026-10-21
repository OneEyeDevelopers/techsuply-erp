package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "departamentos")
public class Departamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String codigo;
    private String nombre;
    private boolean activo;

    protected Departamento() {
    }

    public Departamento(Long id) {
        this.id = id;
    }

    public Departamento(String codigo, String nombre) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Datos de departamento incompletos");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.activo = true;
    }

    public Long getId() { return id; }
}
