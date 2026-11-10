package com.techsupply.erp.inventario.dominio;

import com.techsupply.erp.maestra.dominio.Producto;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "detalles_conteo")
public class DetalleConteo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int cantidadSistema;
    private Integer cantidadContada;
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    protected DetalleConteo() {
    }

    public DetalleConteo(Producto producto, int cantidadSistema) {
        if (producto == null || cantidadSistema < 0) {
            throw new IllegalArgumentException("Datos de detalle de conteo inválidos");
        }
        this.producto = producto;
        this.cantidadSistema = cantidadSistema;
    }

    public void capturar(int cantidadContada) {
        if (cantidadContada < 0) {
            throw new IllegalArgumentException("La cantidad contada no puede ser negativa");
        }
        this.cantidadContada = cantidadContada;
    }

    public int diferencia() {
        if (cantidadContada == null) {
            throw new IllegalStateException("El detalle aún no ha sido capturado");
        }
        return cantidadContada - cantidadSistema;
    }

    public boolean estaCapturado() { return cantidadContada != null; }
    public int getCantidadSistema() { return cantidadSistema; }
    public Integer getCantidadContada() { return cantidadContada; }
}
