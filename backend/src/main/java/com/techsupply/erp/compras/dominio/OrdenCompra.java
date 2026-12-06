package com.techsupply.erp.compras.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordenes_compra")
public class OrdenCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private Instant fecha;
    @Enumerated(EnumType.STRING)
    private EstadoOrdenCompra estado;
    private BigDecimal total;
    @Column(name = "proveedor_id", nullable = false)
    private Long proveedorId;
    @ManyToOne
    @JoinColumn(name = "requisicion_id")
    private Requisicion requisicion;
    @Column(name = "departamento_id", nullable = false)
    private Long departamentoId;
    @Column(name = "creada_por_usuario_id", nullable = false)
    private Long creadaPorUsuarioId;
    @OneToMany(mappedBy = "ordenCompra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleOC> detalles = new ArrayList<>();
    @OneToMany(mappedBy = "ordenCompra")
    private List<Recepcion> recepciones = new ArrayList<>();

    protected OrdenCompra() {
    }

    public OrdenCompra(Long id) { this.id = id; }

    OrdenCompra(String numero) {
        this.numero = numero;
        this.fecha = Instant.now();
        this.estado = EstadoOrdenCompra.BORRADOR;
        this.total = BigDecimal.ZERO;
    }

    public OrdenCompra(String numero, Long proveedorId) {
        if (numero == null || numero.isBlank() || proveedorId == null) {
            throw new IllegalArgumentException("Datos de orden de compra incompletos");
        }
        this.numero = numero;
        this.proveedorId = proveedorId;
        this.fecha = Instant.now();
        this.estado = EstadoOrdenCompra.BORRADOR;
        this.total = BigDecimal.ZERO;
    }

    public OrdenCompra(String numero, Long proveedorId, Long departamentoId) {
        if (numero == null || numero.isBlank() || proveedorId == null || departamentoId == null) {
            throw new IllegalArgumentException("Datos de orden de compra incompletos");
        }
        this.numero = numero;
        this.proveedorId = proveedorId;
        this.departamentoId = departamentoId;
        this.fecha = Instant.now();
        this.estado = EstadoOrdenCompra.BORRADOR;
        this.total = BigDecimal.ZERO;
    }

    public void agregarDetalle(DetalleOC detalle) {
        if (estado != EstadoOrdenCompra.BORRADOR || detalle == null) {
            throw new IllegalStateException("No se puede modificar la orden de compra");
        }
        detalle.asignarOrdenCompra(this);
        detalles.add(detalle);
        total = calcularTotal();
    }

    /** Solo en BORRADOR: quita todas las líneas para volver a capturarlas. */
    public void limpiarDetalles() {
        if (estado != EstadoOrdenCompra.BORRADOR) {
            throw new IllegalStateException("Solo se puede modificar una orden en borrador");
        }
        detalles.clear();
        total = BigDecimal.ZERO;
    }

    /** Solo en BORRADOR: cambia el proveedor de la orden. */
    public void cambiarProveedor(Long proveedorId) {
        if (estado != EstadoOrdenCompra.BORRADOR || proveedorId == null) {
            throw new IllegalStateException("Solo se puede cambiar el proveedor en borrador");
        }
        this.proveedorId = proveedorId;
    }

    public void asignarCreadaPorUsuario(Long usuarioId) {
        if (usuarioId == null) {
            throw new IllegalArgumentException("El usuario creador es obligatorio");
        }
        this.creadaPorUsuarioId = usuarioId;
    }

    public void emitir() {
        if (estado != EstadoOrdenCompra.BORRADOR || detalles.isEmpty()) {
            throw new IllegalStateException("La orden de compra no está lista para emitirse");
        }
        estado = EstadoOrdenCompra.EMITIDA;
    }

    public void enviar() {
        if (estado != EstadoOrdenCompra.BORRADOR || detalles.isEmpty()) {
            throw new IllegalStateException("La orden de compra no está lista para enviarse");
        }
        estado = EstadoOrdenCompra.ENVIADA;
    }

    public void cancelar() {
        if (estado == EstadoOrdenCompra.RECIBIDA || estado == EstadoOrdenCompra.CANCELADA) {
            throw new IllegalStateException("La orden de compra no puede cancelarse");
        }
        estado = EstadoOrdenCompra.CANCELADA;
    }

    public BigDecimal calcularTotal() {
        return detalles.stream().map(detalle -> detalle.subtotal().add(detalle.importeIva()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public Instant getFecha() { return fecha; }
    public EstadoOrdenCompra getEstado() { return estado; }
    public BigDecimal getTotal() { return total; }
    public Long getProveedorId() { return proveedorId; }
    public Long getDepartamentoId() { return departamentoId; }
    public Long getCreadaPorUsuarioId() { return creadaPorUsuarioId; }
    public List<DetalleOC> getDetalles() { return List.copyOf(detalles); }
    public List<Recepcion> getRecepciones() { return List.copyOf(recepciones); }
    public void agregarRecepcion(Recepcion recepcion) {
        if (recepcion == null) {
            throw new IllegalArgumentException("La recepción es obligatoria");
        }
        recepciones.add(recepcion);
    }

    public void actualizarEstadoRecepcion() {
        boolean completa = detalles.stream().allMatch(detalle -> detalle.cantidadPendiente() == 0);
        estado = completa ? EstadoOrdenCompra.RECIBIDA : EstadoOrdenCompra.PARCIALMENTE_RECIBIDA;
    }
}
