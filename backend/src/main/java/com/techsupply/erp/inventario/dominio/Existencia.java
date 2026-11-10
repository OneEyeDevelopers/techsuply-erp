package com.techsupply.erp.inventario.dominio;

import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.maestra.dominio.Producto;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "existencias")
public class Existencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;
    @ManyToOne(optional = false)
    @JoinColumn(name = "almacen_id")
    private Almacen almacen;
    private int cantidadFisica;
    private int cantidadReservada;
    private BigDecimal costoPromedio;
    @Version
    private Integer version;

    protected Existencia() {
    }

    public Existencia(Producto producto, Almacen almacen, int cantidadFisica,
            BigDecimal costoPromedio) {
        validarReferencia(producto, almacen);
        validarNoNegativo(cantidadFisica, "La cantidad física no puede ser negativa");
        validarCosto(costoPromedio);
        this.producto = producto;
        this.almacen = almacen;
        this.cantidadFisica = cantidadFisica;
        this.costoPromedio = costoPromedio;
        this.cantidadReservada = 0;
    }

    public int disponible() {
        return cantidadFisica - cantidadReservada;
    }

    public void reservar(int cantidad) {
        validarCantidadPositiva(cantidad);
        if (cantidad > disponible()) {
            throw new IllegalArgumentException("La cantidad excede la existencia disponible");
        }
        cantidadReservada += cantidad;
    }

    public void liberar(int cantidad) {
        validarCantidadPositiva(cantidad);
        if (cantidad > cantidadReservada) {
            throw new IllegalArgumentException("La cantidad excede la existencia reservada");
        }
        cantidadReservada -= cantidad;
    }

    public void registrarEntrada(int cantidad, BigDecimal costo) {
        validarCantidadPositiva(cantidad);
        validarCosto(costo);
        BigDecimal valorAnterior = costoPromedio.multiply(BigDecimal.valueOf(cantidadFisica));
        BigDecimal valorEntrada = costo.multiply(BigDecimal.valueOf(cantidad));
        cantidadFisica += cantidad;
        costoPromedio = valorAnterior.add(valorEntrada)
                .divide(BigDecimal.valueOf(cantidadFisica), 4, RoundingMode.HALF_UP);
    }

    public void registrarSalida(int cantidad) {
        validarCantidadPositiva(cantidad);
        if (cantidad > disponible()) {
            throw new IllegalArgumentException("La cantidad excede la existencia disponible");
        }
        cantidadFisica -= cantidad;
    }

    private static void validarReferencia(Producto producto, Almacen almacen) {
        if (producto == null || almacen == null) {
            throw new IllegalArgumentException("Producto y almacén son obligatorios");
        }
    }

    private static void validarCantidadPositiva(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser positiva");
        }
    }

    private static void validarNoNegativo(int cantidad, String mensaje) {
        if (cantidad < 0) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private static void validarCosto(BigDecimal costo) {
        if (costo == null || costo.signum() < 0) {
            throw new IllegalArgumentException("El costo debe ser no negativo");
        }
    }

    public int getCantidadFisica() { return cantidadFisica; }
    public int getCantidadReservada() { return cantidadReservada; }
    public BigDecimal getCostoPromedio() { return costoPromedio; }
    public Integer getVersion() { return version; }
    public Producto getProducto() { return producto; }
    public Almacen getAlmacen() { return almacen; }
}
