package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rutas_entrega")
public class RutaEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String codigo;
    private String nombre;
    private String transportista;
    private boolean activo;
    @OneToMany(mappedBy = "ruta")
    private List<ZonaEntrega> zonas = new ArrayList<>();

    protected RutaEntrega() {
    }

    public RutaEntrega(Long id) {
        this.id = id;
    }

    public RutaEntrega(String codigo, String nombre) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Datos de ruta incompletos");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.activo = true;
    }

    public Long getId() { return id; }
}
