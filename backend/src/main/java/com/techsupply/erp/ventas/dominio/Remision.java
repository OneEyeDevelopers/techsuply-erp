package com.techsupply.erp.ventas.dominio;

import com.techsupply.erp.maestra.dominio.Almacen;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "remisiones")
public class Remision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "orden_venta_id")
    private OrdenVenta ordenVenta;
    private String numero;
    private Instant fecha;
    @Column(name = "emitida_por_usuario_id", nullable = false)
    private Long emitidaPorUsuarioId;
    @ManyToOne(optional = false)
    @JoinColumn(name = "almacen_id")
    private Almacen almacen;
    @OneToMany(mappedBy = "remision", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleRemision> detalles = new ArrayList<>();

    protected Remision() {
    }

    public Remision(Long id) {
        this.id = id;
    }

    public Remision(String numero, OrdenVenta ordenVenta, Almacen almacen, Long emitidaPorUsuarioId) {
        if (numero == null || numero.isBlank() || ordenVenta == null || almacen == null
                || emitidaPorUsuarioId == null) {
            throw new IllegalArgumentException("Datos de remisión incompletos");
        }
        this.numero = numero;
        this.ordenVenta = ordenVenta;
        this.almacen = almacen;
        this.emitidaPorUsuarioId = emitidaPorUsuarioId;
        this.fecha = Instant.now();
    }

    public void agregarDetalle(DetalleRemision detalle) {
        if (detalle == null) {
            throw new IllegalArgumentException("El detalle de remisión es obligatorio");
        }
        detalle.asignarRemision(this);
        detalles.add(detalle);
    }

    public Long getId() { return id; }
    public OrdenVenta getOrdenVenta() { return ordenVenta; }
    public String getNumero() { return numero; }
    public Instant getFecha() { return fecha; }
    public Almacen getAlmacen() { return almacen; }
    public Long getEmitidaPorUsuarioId() { return emitidaPorUsuarioId; }
    public List<DetalleRemision> getDetalles() { return List.copyOf(detalles); }
}
