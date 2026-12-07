package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String identificadorFiscal;
    private String contacto;
    private String telefono;
    private String correo;
    private String direccion;
    private BigDecimal limiteCredito;
    private Integer plazoCreditoDias;
    private boolean activo;
    @ManyToOne
    @JoinColumn(name = "zona_entrega_id")
    private ZonaEntrega zonaEntrega;
    @ManyToOne
    @JoinColumn(name = "ejecutivo_ventas_id")
    private Empleado ejecutivoVentas;

    protected Cliente() {
    }

    public Cliente(Long id) {
        this.id = id;
    }

    public Cliente(String nombre, BigDecimal limiteCredito, Integer plazoCreditoDias) {
        if (nombre == null || nombre.isBlank() || limiteCredito == null || limiteCredito.signum() < 0
                || plazoCreditoDias == null || plazoCreditoDias < 0) {
            throw new IllegalArgumentException("Datos de cliente incompletos o inválidos");
        }
        this.nombre = nombre;
        this.limiteCredito = limiteCredito;
        this.plazoCreditoDias = plazoCreditoDias;
        this.activo = true;
    }

    public void actualizarDatos(String nombre, String identificadorFiscal, String contacto,
            String telefono, String correo, String direccion,
            BigDecimal limiteCredito, Integer plazoCreditoDias) {
        if (nombre == null || nombre.isBlank() || limiteCredito == null || limiteCredito.signum() < 0
                || plazoCreditoDias == null || plazoCreditoDias < 0) {
            throw new IllegalArgumentException("Datos de cliente incompletos o inválidos");
        }
        this.nombre = nombre;
        this.identificadorFiscal = identificadorFiscal;
        this.contacto = contacto;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.limiteCredito = limiteCredito;
        this.plazoCreditoDias = plazoCreditoDias;
    }

    public void darDeBaja() {
        this.activo = false;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getIdentificadorFiscal() { return identificadorFiscal; }
    public String getContacto() { return contacto; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public String getDireccion() { return direccion; }
    public BigDecimal getLimiteCredito() { return limiteCredito; }
    public Integer getPlazoCreditoDias() { return plazoCreditoDias; }
    public boolean isActivo() { return activo; }
    public ZonaEntrega getZonaEntrega() { return zonaEntrega; }
    public Empleado getEjecutivoVentas() { return ejecutivoVentas; }
}
