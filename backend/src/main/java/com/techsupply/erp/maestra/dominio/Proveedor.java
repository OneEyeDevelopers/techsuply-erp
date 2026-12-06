package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "proveedores")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String identificadorFiscal;
    private String contacto;
    private String telefono;
    private String correo;
    private String direccion;
    private Integer diasCredito;
    private boolean activo;
    @OneToMany(mappedBy = "proveedor")
    private List<HistorialPrecioProveedor> historialPrecios = new ArrayList<>();

    protected Proveedor() {
    }

    public Proveedor(Long id) {
        this.id = id;
    }

    public Proveedor(String nombre, Integer diasCredito) {
        if (nombre == null || nombre.isBlank() || diasCredito == null || diasCredito < 0) {
            throw new IllegalArgumentException("Datos de proveedor incompletos o inválidos");
        }
        this.nombre = nombre;
        this.diasCredito = diasCredito;
        this.activo = true;
    }

    public HistorialPrecioProveedor registrarPrecio(Producto producto, BigDecimal precio,
            Long ordenCompraId) {
        if (producto == null || precio == null || precio.signum() < 0) {
            throw new IllegalArgumentException("Producto y precio válido son obligatorios");
        }
        HistorialPrecioProveedor registro =
                new HistorialPrecioProveedor(this, producto, precio, Instant.now(), ordenCompraId);
        historialPrecios.add(registro);
        return registro;
    }

    public void actualizarDatos(String nombre, Integer diasCredito) {
        if (nombre == null || nombre.isBlank() || diasCredito == null || diasCredito < 0) {
            throw new IllegalArgumentException("Datos de proveedor incompletos o inválidos");
        }
        this.nombre = nombre;
        this.diasCredito = diasCredito;
    }

    public void actualizarDatos(String nombre, String identificadorFiscal, String contacto,
            String telefono, String correo, String direccion, Integer diasCredito) {
        if (nombre == null || nombre.isBlank() || diasCredito == null || diasCredito < 0) {
            throw new IllegalArgumentException("Datos de proveedor incompletos o inválidos");
        }
        this.nombre = nombre;
        this.identificadorFiscal = identificadorFiscal;
        this.contacto = contacto;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.diasCredito = diasCredito;
    }

    public void darDeBaja() {
        activo = false;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getIdentificadorFiscal() { return identificadorFiscal; }
    public String getContacto() { return contacto; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public String getDireccion() { return direccion; }
    public Integer getDiasCredito() { return diasCredito; }
    public boolean isActivo() { return activo; }
}
