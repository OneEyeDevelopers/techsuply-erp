package com.techsupply.erp.inventario.dominio;

import com.techsupply.erp.compras.dominio.DevolucionProveedor;
import com.techsupply.erp.compras.dominio.Recepcion;
import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.maestra.dominio.Producto;
import com.techsupply.erp.ventas.dominio.Remision;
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
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "movimientos_inventario")
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;
    @ManyToOne(optional = false)
    @JoinColumn(name = "almacen_id")
    private Almacen almacen;
    @Enumerated(EnumType.STRING)
    private TipoMovimiento tipo;
    @Enumerated(EnumType.STRING)
    private MotivoMovimiento motivo;
    private int cantidad;
    private BigDecimal costoUnitario;
    private Instant fecha;
    @Transient
    private Existencia existencia;
    @ManyToOne
    @JoinColumn(name = "recepcion_id")
    private Recepcion recepcion;
    @ManyToOne
    @JoinColumn(name = "remision_id")
    private Remision remision;
    @ManyToOne
    @JoinColumn(name = "ajuste_inventario_id")
    private AjusteInventario ajusteInventario;
    @ManyToOne
    @JoinColumn(name = "devolucion_proveedor_id")
    private DevolucionProveedor devolucionProveedor;

    protected MovimientoInventario() {
    }

    public MovimientoInventario(Producto producto, Almacen almacen, TipoMovimiento tipo,
            MotivoMovimiento motivo, int cantidad, BigDecimal costoUnitario, Instant fecha,
            Existencia existencia, Recepcion recepcion, Remision remision,
            AjusteInventario ajusteInventario, DevolucionProveedor devolucionProveedor) {
        if (producto == null || almacen == null || tipo == null || motivo == null
                || fecha == null || costoUnitario == null || costoUnitario.signum() < 0
                || cantidad <= 0) {
            throw new IllegalArgumentException("Datos de movimiento incompletos o inválidos");
        }
        if (contarOrigenes(recepcion, remision, ajusteInventario, devolucionProveedor) != 1) {
            throw new IllegalArgumentException("El movimiento debe tener exactamente un origen");
        }
        this.producto = producto;
        this.almacen = almacen;
        this.tipo = tipo;
        this.motivo = motivo;
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario;
        this.fecha = fecha;
        this.existencia = existencia;
        this.recepcion = recepcion;
        this.remision = remision;
        this.ajusteInventario = ajusteInventario;
        this.devolucionProveedor = devolucionProveedor;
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
    public MotivoMovimiento getMotivo() { return motivo; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getCostoUnitario() { return costoUnitario; }
    public Instant getFecha() { return fecha; }
}
