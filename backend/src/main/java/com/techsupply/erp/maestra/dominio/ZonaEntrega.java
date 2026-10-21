package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "zonas_entrega")
public class ZonaEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String codigo;
    private String nombre;
    private boolean activo;
    @ManyToOne
    @JoinColumn(name = "ruta_entrega_id")
    private RutaEntrega ruta;

    protected ZonaEntrega() {
    }

    public ZonaEntrega(Long id) {
        this.id = id;
    }

    public ZonaEntrega(String codigo, String nombre, RutaEntrega ruta) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Datos de zona incompletos");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.ruta = ruta;
        this.activo = true;
    }

    public Long getId() { return id; }
}
