package com.techsupply.erp.inventario.dominio;

import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.maestra.dominio.Producto;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.time.Instant;

@Entity
@Table(name = "ajustes_inventario")
public class AjusteInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;
    @ManyToOne(optional = false)
    @JoinColumn(name = "almacen_id")
    private Almacen almacen;
    @Enumerated(EnumType.STRING)
    private TipoAjuste tipo;
    private int cantidad;
    private String motivo;
    @Enumerated(EnumType.STRING)
    private EstadoAjuste estado;
    private Instant fecha;
    @ManyToOne
    @JoinColumn(name = "detalle_conteo_id")
    private DetalleConteo detalleConteo;
    @Column(name = "solicitado_por_usuario_id", nullable = false)
    private Long solicitadoPorUsuarioId;
    @Column(name = "autorizado_por_usuario_id")
    private Long autorizadoPorUsuarioId;

    protected AjusteInventario() {
    }

    public AjusteInventario(String numero, TipoAjuste tipo, int cantidad, String motivo,
            Producto producto, Almacen almacen, Instant fecha) {
        if (numero == null || numero.isBlank() || tipo == null || cantidad <= 0
                || motivo == null || motivo.isBlank() || producto == null || almacen == null
                || fecha == null) {
            throw new IllegalArgumentException("Datos de ajuste incompletos o inválidos");
        }
        this.numero = numero;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.motivo = motivo;
        this.producto = producto;
        this.almacen = almacen;
        this.fecha = fecha;
        this.estado = EstadoAjuste.PENDIENTE;
    }

    public AjusteInventario(String numero, TipoAjuste tipo, int cantidad, String motivo,
            Producto producto, Almacen almacen, Instant fecha, Long solicitadoPorUsuarioId) {
        this(numero, tipo, cantidad, motivo, producto, almacen, fecha);
        if (solicitadoPorUsuarioId == null) {
            throw new IllegalArgumentException("El usuario solicitante es obligatorio");
        }
        this.solicitadoPorUsuarioId = solicitadoPorUsuarioId;
    }

    public void aplicar() {
        validarPendiente();
        estado = EstadoAjuste.APLICADO;
    }

    public void rechazar() {
        validarPendiente();
        estado = EstadoAjuste.RECHAZADO;
    }

    public void autorizar(Long autorizadoPorUsuarioId) {
        if (autorizadoPorUsuarioId == null) {
            throw new IllegalArgumentException("El usuario autorizador es obligatorio");
        }
        this.autorizadoPorUsuarioId = autorizadoPorUsuarioId;
    }

    private void validarPendiente() {
        if (estado != EstadoAjuste.PENDIENTE) {
            throw new IllegalStateException("El ajuste ya fue resuelto");
        }
    }

    public EstadoAjuste getEstado() { return estado; }
    public TipoAjuste getTipo() { return tipo; }
    public int getCantidad() { return cantidad; }
    public DetalleConteo getDetalleConteo() { return detalleConteo; }
    public Long getSolicitadoPorUsuarioId() { return solicitadoPorUsuarioId; }
    public Long getAutorizadoPorUsuarioId() { return autorizadoPorUsuarioId; }
}
