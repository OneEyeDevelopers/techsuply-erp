package com.techsupply.erp.compras.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

@Entity
@Table(name = "devoluciones_proveedor")
public class DevolucionProveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private int cantidad;
    private String motivo;
    private Instant fecha;
    private Long registradaPorUsuarioId;
    @ManyToOne(optional = false)
    @JoinColumn(name = "detalle_recepcion_id")
    private DetalleRecepcion detalleRecepcion;

    protected DevolucionProveedor() {
    }

    public DevolucionProveedor(Long id) {
        this.id = id;
    }

    public DevolucionProveedor(String numero, DetalleRecepcion detalleRecepcion, int cantidad,
            String motivo, Long registradaPorUsuarioId) {
        if (numero == null || numero.isBlank() || detalleRecepcion == null || cantidad <= 0
                || cantidad > detalleRecepcion.getCantidad() || motivo == null
                || motivo.isBlank() || registradaPorUsuarioId == null) {
            throw new IllegalArgumentException("Datos de devolución inválidos");
        }
        this.numero = numero;
        this.detalleRecepcion = detalleRecepcion;
        this.cantidad = cantidad;
        this.motivo = motivo;
        this.registradaPorUsuarioId = registradaPorUsuarioId;
        this.fecha = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getMotivo() {
        return motivo;
    }

    public Instant getFecha() {
        return fecha;
    }

    public Long getRegistradaPorUsuarioId() {
        return registradaPorUsuarioId;
    }

    public DetalleRecepcion getDetalleRecepcion() {
        return detalleRecepcion;
    }
}
