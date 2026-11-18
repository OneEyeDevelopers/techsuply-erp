package com.techsupply.erp.inventario.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Column;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "movimientos_inventario")
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "producto_id", nullable = false)
    private Long productoId;
    @Column(name = "almacen_id", nullable = false)
    private Long almacenId;
    @Enumerated(EnumType.STRING)
    private TipoMovimiento tipo;
    @Enumerated(EnumType.STRING)
    private MotivoMovimiento motivo;
    private int cantidad;
    private BigDecimal costoUnitario;
    private Instant fecha;
    @Transient
    private Existencia existencia;
    @Column(name = "recepcion_id")
    private Long recepcionId;
    @Column(name = "remision_id")
    private Long remisionId;
    @ManyToOne
    @JoinColumn(name = "ajuste_inventario_id")
    private AjusteInventario ajusteInventario;
    @Column(name = "devolucion_proveedor_id")
    private Long devolucionProveedorId;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    protected MovimientoInventario() {
    }

    public MovimientoInventario(Long productoId, Long almacenId, TipoMovimiento tipo,
            MotivoMovimiento motivo, int cantidad, BigDecimal costoUnitario, Instant fecha,
            Existencia existencia, Long recepcionId, Long remisionId,
            AjusteInventario ajusteInventario, Long devolucionProveedorId) {
        if (productoId == null || almacenId == null || tipo == null || motivo == null
                || fecha == null || costoUnitario == null || costoUnitario.signum() < 0
                || cantidad <= 0) {
            throw new IllegalArgumentException("Datos de movimiento incompletos o inválidos");
        }
        if (contarOrigenes(recepcionId, remisionId, ajusteInventario, devolucionProveedorId) != 1) {
            throw new IllegalArgumentException("El movimiento debe tener exactamente un origen");
        }
        this.productoId = productoId;
        this.almacenId = almacenId;
        this.tipo = tipo;
        this.motivo = motivo;
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario;
        this.fecha = fecha;
        this.existencia = existencia;
        this.recepcionId = recepcionId;
        this.remisionId = remisionId;
        this.ajusteInventario = ajusteInventario;
        this.devolucionProveedorId = devolucionProveedorId;
    }

    public MovimientoInventario(Long productoId, Long almacenId, TipoMovimiento tipo,
            MotivoMovimiento motivo, int cantidad, BigDecimal costoUnitario, Instant fecha,
            Existencia existencia, Long recepcionId, Long remisionId,
            AjusteInventario ajusteInventario, Long devolucionProveedorId, Long usuarioId) {
        this(productoId, almacenId, tipo, motivo, cantidad, costoUnitario, fecha,
                existencia, recepcionId, remisionId, ajusteInventario, devolucionProveedorId);
        if (usuarioId == null) {
            throw new IllegalArgumentException("El usuario responsable es obligatorio");
        }
        this.usuarioId = usuarioId;
    }

    private static int contarOrigenes(Object... origenes) {
        int cantidad = 0;
        for (Object origen : origenes) {
            if (origen != null) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public TipoMovimiento getTipo() { return tipo; }
    public Long getProductoId() { return productoId; }
    public Long getAlmacenId() { return almacenId; }
    public Long getRecepcionId() { return recepcionId; }
    public Long getRemisionId() { return remisionId; }
    public Long getDevolucionProveedorId() { return devolucionProveedorId; }
    public Long getUsuarioId() { return usuarioId; }
    public MotivoMovimiento getMotivo() { return motivo; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public Instant getFecha() { return fecha; }
}
