package com.techsupply.erp.comun.tipos;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "secuencias")
public class Secuencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String tipoDocumento;
    private String prefijo;
    private long ultimoNumero;

    protected Secuencia() {
    }

    public Secuencia(String tipoDocumento, String prefijo) {
        if (tipoDocumento == null || tipoDocumento.isBlank()) {
            throw new IllegalArgumentException("tipoDocumento es obligatorio");
        }
        this.tipoDocumento = tipoDocumento;
        this.prefijo = prefijo;
    }

    public synchronized long siguiente() {
        return ++ultimoNumero;
    }

    public Long getId() { return id; }
    public String getTipoDocumento() { return tipoDocumento; }
    public String getPrefijo() { return prefijo; }
    public long getUltimoNumero() { return ultimoNumero; }
}
