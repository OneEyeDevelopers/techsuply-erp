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

    public HistorialPrecioProveedor registrarPrecio(Producto producto, BigDecimal precio) {
        if (producto == null || precio == null || precio.signum() < 0) {
            throw new IllegalArgumentException("Producto y precio válido son obligatorios");
        }
        HistorialPrecioProveedor registro = new HistorialPrecioProveedor(this, producto, precio, Instant.now());
        historialPrecios.add(registro);
        return registro;
    }

    public Long getId() { return id; }
}
