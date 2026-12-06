package com.techsupply.erp.inventario.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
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
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @ManyToOne(optional = false)
    @JoinColumn(name = "conteo_id", nullable = false)
    private Conteo conteo;

    protected DetalleConteo() {
    }

    public DetalleConteo(Long productoId, int cantidadSistema) {
        if (productoId == null || cantidadSistema < 0) {
            throw new IllegalArgumentException("Datos de detalle de conteo inválidos");
        }
        this.productoId = productoId;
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
    void asignarConteo(Conteo conteo) {
        if (conteo == null) {
            throw new IllegalArgumentException("El conteo es obligatorio");
        }
        this.conteo = conteo;
    }
    public int getCantidadSistema() { return cantidadSistema; }
    public Integer getCantidadContada() { return cantidadContada; }
    public Long getId() { return id; }
    public Long getProductoId() { return productoId; }
}
