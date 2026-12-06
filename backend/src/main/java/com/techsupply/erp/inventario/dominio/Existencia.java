package com.techsupply.erp.inventario.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @Column(name = "almacen_id", nullable = false)
    private Long almacenId;
    private int cantidadFisica;
    private int cantidadReservada;
    private BigDecimal costoPromedio;
    @Version
    private Integer version;

    protected Existencia() {
    }

    public Existencia(Long productoId, Long almacenId, int cantidadFisica,
            BigDecimal costoPromedio) {
        validarReferencia(productoId, almacenId);
        validarNoNegativo(cantidadFisica, "La cantidad física no puede ser negativa");
        validarCosto(costoPromedio);
        this.productoId = productoId;
        this.almacenId = almacenId;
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

    private static void validarReferencia(Long productoId, Long almacenId) {
        if (productoId == null || almacenId == null) {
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
    public Long getId() { return id; }
    public Long getProductoId() { return productoId; }
    public Long getAlmacenId() { return almacenId; }
}
