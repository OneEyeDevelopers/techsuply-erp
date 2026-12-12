package com.techsupply.erp.contabilidad.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "cuentas_contables")
public class CuentaContable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String codigo;
    private String nombre;
    @Enumerated(EnumType.STRING)
    private TipoCuenta tipo;
    @Enumerated(EnumType.STRING)
    private Naturaleza naturaleza;
    private int nivel;
    private boolean aceptaMovimientos;
    private boolean activa;
    @ManyToOne
    @JoinColumn(name = "cuenta_padre_id")
    private CuentaContable padre;

    protected CuentaContable() {
    }

    public CuentaContable(Long id) {
        this.id = id;
    }

    public CuentaContable(String codigo, String nombre, TipoCuenta tipo, Naturaleza naturaleza,
            int nivel, boolean aceptaMovimientos, CuentaContable padre) {
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()
                || tipo == null || naturaleza == null || nivel < 1
                || (padre != null && padre == this)) {
            throw new IllegalArgumentException("Datos de cuenta contable inválidos");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipo = tipo;
        this.naturaleza = naturaleza;
        this.nivel = nivel;
        this.aceptaMovimientos = aceptaMovimientos;
        this.padre = padre;
        this.activa = true;
    }

    public boolean esDetalle() {
        return aceptaMovimientos;
    }

    public Long getId() { return id; }
    public boolean isActiva() { return activa; }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public TipoCuenta getTipo() { return tipo; }
    public Naturaleza getNaturaleza() { return naturaleza; }
    public int getNivel() { return nivel; }
    public CuentaContable getPadre() { return padre; }

    public void desactivar() {
        this.activa = false;
    }

    public void activar() {
        this.activa = true;
    }
}
