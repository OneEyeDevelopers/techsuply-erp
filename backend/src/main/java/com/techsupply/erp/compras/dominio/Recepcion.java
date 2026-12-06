package com.techsupply.erp.compras.dominio;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recepciones")
public class Recepcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "orden_compra_id")
    private OrdenCompra ordenCompra;
    private String numero;
    private Instant fecha;
    @Enumerated(EnumType.STRING)
    private EstadoRecepcion estado;
    @Column(name = "almacen_id", nullable = false)
    private Long almacenId;
    @Column(name = "registrada_por_usuario_id", nullable = false)
    private Long registradaPorUsuarioId;
    @OneToMany(mappedBy = "recepcion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleRecepcion> detalles = new ArrayList<>();

    protected Recepcion() {
    }

    public Recepcion(Long id) {
        this.id = id;
    }

    public Recepcion(String numero, OrdenCompra ordenCompra, Long almacenId) {
        if (numero == null || numero.isBlank() || ordenCompra == null || almacenId == null) {
            throw new IllegalArgumentException("Datos de recepción incompletos");
        }
        this.numero = numero;
        this.ordenCompra = ordenCompra;
        this.almacenId = almacenId;
        this.fecha = Instant.now();
        // Nace en revisión; se confirma al validar cantidad, calidad y precio (RF-010).
        this.estado = EstadoRecepcion.EN_REVISION;
    }

    public Recepcion(String numero, OrdenCompra ordenCompra, Long almacenId,
            Long registradaPorUsuarioId) {
        this(numero, ordenCompra, almacenId);
        if (registradaPorUsuarioId == null) {
            throw new IllegalArgumentException("El usuario registrador es obligatorio");
        }
        this.registradaPorUsuarioId = registradaPorUsuarioId;
    }

    public void agregarDetalle(DetalleRecepcion detalle) {
        if (estado == EstadoRecepcion.CONFIRMADA || detalle == null) {
            throw new IllegalStateException("No se puede modificar la recepción");
        }
        detalle.asignarRecepcion(this);
        detalles.add(detalle);
    }

    public boolean requiereAutorizacion() {
        return estado == EstadoRecepcion.EN_REVISION;
    }

    public void confirmar() {
        if (estado != EstadoRecepcion.EN_REVISION || detalles.isEmpty()) {
            throw new IllegalStateException("La recepción no está lista para confirmarse");
        }
        estado = EstadoRecepcion.CONFIRMADA;
    }

    public Long getId() {
        return id;
    }
    public String getNumero() { return numero; }
    public Instant getFecha() { return fecha; }
    public EstadoRecepcion getEstado() { return estado; }
    public OrdenCompra getOrdenCompra() { return ordenCompra; }
    public Long getAlmacenId() { return almacenId; }
    public Long getRegistradaPorUsuarioId() { return registradaPorUsuarioId; }
    public List<DetalleRecepcion> getDetalles() { return List.copyOf(detalles); }
}
