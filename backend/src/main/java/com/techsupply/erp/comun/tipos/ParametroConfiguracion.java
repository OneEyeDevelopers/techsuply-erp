package com.techsupply.erp.comun.tipos;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "parametros_configuracion")
public class ParametroConfiguracion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ambito;
    private String clave;
    private String valor;
    private String descripcion;

    protected ParametroConfiguracion() {
    }

    public ParametroConfiguracion(String ambito, String clave, String valor, String descripcion) {
        this.ambito = requireText(ambito, "ambito");
        this.clave = requireText(clave, "clave");
        this.valor = valor;
        this.descripcion = descripcion;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " es obligatorio");
        }
        return value;
    }

    public Long getId() { return id; }
    public String getAmbito() { return ambito; }
    public String getClave() { return clave; }
    public String getValor() { return valor; }
    public String getDescripcion() { return descripcion; }
}
