package com.techsupply.erp.ventas.dominio;

import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.maestra.dominio.Cliente;
import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.Entity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "ordenes_venta")
public class OrdenVenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private Instant fecha;
    @Enumerated(EnumType.STRING)
    private CanalVenta canal;
    @Enumerated(EnumType.STRING)
    private EstadoOrdenVenta estado;
    private BigDecimal total;
    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;
    @ManyToOne
    @JoinColumn(name = "almacen_id")
    private Almacen almacen;
    @ManyToOne(optional = false)
    @JoinColumn(name = "creada_por_usuario_id")
    private Usuario creadaPor;
    @ManyToOne
    @JoinColumn(name = "vendedor_id")
    private com.techsupply.erp.maestra.dominio.Empleado vendedor;
    @ManyToOne
    @JoinColumn(name = "cotizacion_id")
    private Cotizacion cotizacion;
    @OneToMany(mappedBy = "ordenVenta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleOV> detalles = new ArrayList<>();

    protected OrdenVenta() {
    }

    public OrdenVenta(Long id) { this.id = id; }

    public OrdenVenta(String numero, Cliente cliente, com.techsupply.erp.maestra.dominio.Empleado vendedor,
            CanalVenta canal) {
        if (numero == null || numero.isBlank() || cliente == null || canal == null) {
            throw new IllegalArgumentException("Datos de orden de venta incompletos");
        }
        this.numero = numero;
        this.cliente = cliente;
        this.vendedor = vendedor;
        this.canal = canal;
        this.fecha = Instant.now();
        this.estado = EstadoOrdenVenta.BORRADOR;
        this.total = BigDecimal.ZERO;
    }

    public void agregarDetalle(DetalleOV detalle) {
        if (estado != EstadoOrdenVenta.BORRADOR || detalle == null) {
            throw new IllegalStateException("No se puede modificar la orden");
        }
        detalles.add(detalle);
        total = calcularTotal();
    }

    public void confirmar() {
        if (estado != EstadoOrdenVenta.BORRADOR || detalles.isEmpty()) {
            throw new IllegalStateException("La orden no está lista para confirmarse");
        }
        if (almacen == null) {
            throw new IllegalStateException("La orden confirmada requiere almacén");
        }
        estado = EstadoOrdenVenta.CONFIRMADA;
    }

    public void cancelar() {
        if (estado == EstadoOrdenVenta.FACTURADA || estado == EstadoOrdenVenta.CANCELADA) {
            throw new IllegalStateException("La orden no puede cancelarse");
        }
        estado = EstadoOrdenVenta.CANCELADA;
    }

    public BigDecimal calcularTotal() {
        return detalles.stream().map(detalle -> detalle.subtotal().add(detalle.importeIva()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public EstadoOrdenVenta getEstado() { return estado; }
    public List<DetalleOV> getDetalles() { return List.copyOf(detalles); }
}
