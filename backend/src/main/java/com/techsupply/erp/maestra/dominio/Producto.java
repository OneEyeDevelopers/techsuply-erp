package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sku;
    private String descripcion;
    private String unidadMedida;
    private BigDecimal precio;
    private BigDecimal tasaIva;
    private Integer umbralMinimo;
    private Integer cantidadReorden;
    private Integer stockSeguridad;
    private String codigoAnterior;
    private boolean activo;
    @ManyToOne(optional = false)
    @JoinColumn(name = "linea_producto_id")
    private LineaProducto lineaProducto;
    @ManyToOne
    @JoinColumn(name = "proveedor_principal_id")
    private Proveedor proveedorPrincipal;

    protected Producto() {
    }

    public Producto(Long id) {
        this.id = id;
    }

    public Producto(String sku, String descripcion, String unidadMedida, BigDecimal precio,
            BigDecimal tasaIva, LineaProducto lineaProducto, Proveedor proveedorPrincipal,
            Integer umbralMinimo, Integer cantidadReorden, Integer stockSeguridad,
            String codigoAnterior) {
        if (sku == null || sku.isBlank() || descripcion == null || descripcion.isBlank()
                || unidadMedida == null || unidadMedida.isBlank() || lineaProducto == null) {
            throw new IllegalArgumentException("Datos de producto incompletos");
        }
        validarNoNegativo(precio, "El precio no puede ser negativo");
        if (tasaIva == null || tasaIva.signum() < 0
                || tasaIva.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("La tasa de IVA debe estar entre 0 y 100");
        }
        validarUmbral(umbralMinimo, "El umbral mínimo no puede ser negativo");
        validarUmbral(cantidadReorden, "La cantidad de reorden debe ser mayor a cero");
        validarUmbral(stockSeguridad, "El stock de seguridad no puede ser negativo");
        this.sku = sku;
        this.descripcion = descripcion;
        this.unidadMedida = unidadMedida;
        this.precio = precio;
        this.tasaIva = tasaIva;
        this.lineaProducto = lineaProducto;
        this.proveedorPrincipal = proveedorPrincipal;
        this.umbralMinimo = umbralMinimo;
        this.cantidadReorden = cantidadReorden;
        this.stockSeguridad = stockSeguridad;
        this.codigoAnterior = codigoAnterior;
        this.activo = true;
    }

    public void darDeBaja() {
        activo = false;
    }

    /**
     * Actualiza los datos comerciales del producto. El SKU nunca se modifica (RN-M01).
     */
    public void actualizarDatos(String descripcion, String unidadMedida, BigDecimal precio,
            BigDecimal tasaIva, LineaProducto lineaProducto, Proveedor proveedorPrincipal,
            Integer umbralMinimo, Integer cantidadReorden, Integer stockSeguridad,
            String codigoAnterior) {
        if (descripcion == null || descripcion.isBlank()
                || unidadMedida == null || unidadMedida.isBlank() || lineaProducto == null) {
            throw new IllegalArgumentException("Datos de producto incompletos");
        }
        validarNoNegativo(precio, "El precio no puede ser negativo");
        if (tasaIva == null || tasaIva.signum() < 0
                || tasaIva.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("La tasa de IVA debe estar entre 0 y 100");
        }
        validarUmbral(umbralMinimo, "El umbral mínimo no puede ser negativo");
        validarUmbral(cantidadReorden, "La cantidad de reorden debe ser mayor a cero");
        validarUmbral(stockSeguridad, "El stock de seguridad no puede ser negativo");
        this.descripcion = descripcion;
        this.unidadMedida = unidadMedida;
        this.precio = precio;
        this.tasaIva = tasaIva;
        this.lineaProducto = lineaProducto;
        this.proveedorPrincipal = proveedorPrincipal;
        this.umbralMinimo = umbralMinimo;
        this.cantidadReorden = cantidadReorden;
        this.stockSeguridad = stockSeguridad;
        this.codigoAnterior = codigoAnterior;
    }

    public BigDecimal margen(BigDecimal costoPromedio) {
        validarNoNegativo(costoPromedio, "El costo promedio no puede ser negativo");
        if (precio.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return precio.subtract(costoPromedio)
                .divide(precio, 6, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }

    private static void validarNoNegativo(BigDecimal valor, String mensaje) {
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private static void validarUmbral(Integer valor, String mensaje) {
        if (valor != null && valor < 0) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    public Long getId() {
        return id;
    }
    public String getSku() { return sku; }
    public String getDescripcion() { return descripcion; }
    public String getUnidadMedida() { return unidadMedida; }
    public BigDecimal getPrecio() { return precio; }
    public BigDecimal getTasaIva() { return tasaIva; }
    public boolean isActivo() { return activo; }
    public Integer getUmbralMinimo() { return umbralMinimo; }
    public Integer getCantidadReorden() { return cantidadReorden; }
    public Integer getStockSeguridad() { return stockSeguridad; }
    public String getCodigoAnterior() { return codigoAnterior; }
    public LineaProducto getLineaProducto() { return lineaProducto; }
    public Proveedor getProveedorPrincipal() { return proveedorPrincipal; }
}
