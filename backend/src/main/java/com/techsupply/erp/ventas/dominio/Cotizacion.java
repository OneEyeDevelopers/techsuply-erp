package com.techsupply.erp.ventas.dominio;

import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.maestra.dominio.Cliente;
import com.techsupply.erp.maestra.dominio.Empleado;
import com.techsupply.erp.seguridad.dominio.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cotizaciones")
public class Cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private LocalDate fecha;
    private LocalDate fechaVigencia;
    @Enumerated(EnumType.STRING)
    private EstadoCotizacion estado;
    private BigDecimal total;
    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;
    @ManyToOne(optional = false)
    @JoinColumn(name = "vendedor_id")
    private Empleado vendedor;
    @OneToMany(mappedBy = "cotizacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleCotizacion> detalles = new ArrayList<>();

    protected Cotizacion() {
    }

    public Cotizacion(String numero, Cliente cliente, Empleado vendedor, LocalDate fecha,
            LocalDate fechaVigencia) {
        if (numero == null || numero.isBlank() || cliente == null || vendedor == null || fecha == null
                || fechaVigencia == null || fechaVigencia.isBefore(fecha)) {
            throw new IllegalArgumentException("Datos de cotización inválidos");
        }
        this.numero = numero;
        this.cliente = cliente;
        this.vendedor = vendedor;
        this.fecha = fecha;
        this.fechaVigencia = fechaVigencia;
        this.estado = EstadoCotizacion.BORRADOR;
        this.total = BigDecimal.ZERO;
    }

    public void agregarDetalle(DetalleCotizacion detalle) {
        if (estado != EstadoCotizacion.BORRADOR || detalle == null) {
            throw new IllegalStateException("No se puede modificar la cotización");
        }
        detalle.asignarCotizacion(this);
        detalles.add(detalle);
        total = calcularTotal();
    }

    public BigDecimal calcularTotal() {
        return detalles.stream()
                .map(detalle -> detalle.subtotal().add(detalle.importeIva()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void hacerVigente() {
        if (estado != EstadoCotizacion.BORRADOR || detalles.isEmpty()) {
            throw new IllegalStateException("La cotización no está lista para vigencia");
        }
        if (estaVencida()) {
            throw new IllegalStateException("No se puede hacer vigente una cotización cuya fecha de vigencia ya expiró");
        }
        estado = EstadoCotizacion.VIGENTE;
    }

    public void cancelar() {
        if (estado != EstadoCotizacion.BORRADOR && estado != EstadoCotizacion.VIGENTE) {
            throw new IllegalStateException("Solo se pueden cancelar cotizaciones en borrador o vigentes");
        }
        estado = EstadoCotizacion.CANCELADA;
    }

    public void marcarVencida() {
        if (estado != EstadoCotizacion.VIGENTE) {
            throw new IllegalStateException("Solo se pueden vencer cotizaciones vigentes");
        }
        estado = EstadoCotizacion.VENCIDA;
    }

    public OrdenVenta convertirEnOrden() {
        if (estado != EstadoCotizacion.VIGENTE || estaVencida() || detalles.isEmpty()) {
            throw new IllegalStateException("La cotización no puede convertirse en orden");
        }
        estado = EstadoCotizacion.ACEPTADA;
        OrdenVenta orden = new OrdenVenta(numero, cliente, vendedor, CanalVenta.INTERNO);
        detalles.forEach(detalle -> orden.agregarDetalle(detalle.aOrden()));
        return orden;
    }

    public OrdenVenta convertirEnOrden(String numeroOrden, Almacen almacen, Usuario creadaPor,
            CanalVenta canal) {
        if (estado != EstadoCotizacion.VIGENTE || estaVencida() || detalles.isEmpty()) {
            throw new IllegalStateException("La cotización no puede convertirse en orden");
        }
        CanalVenta canalEfectivo = canal == null ? CanalVenta.INTERNO : canal;
        estado = EstadoCotizacion.ACEPTADA;
        OrdenVenta orden = new OrdenVenta(numeroOrden, cliente, vendedor, canalEfectivo,
                almacen, creadaPor, this);
        detalles.forEach(detalle -> orden.agregarDetalle(detalle.aOrden()));
        return orden;
    }

    public boolean estaVencida() {
        return fechaVigencia.isBefore(LocalDate.now());
    }

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public LocalDate getFecha() { return fecha; }
    public LocalDate getFechaVigencia() { return fechaVigencia; }
    public EstadoCotizacion getEstado() { return estado; }
    public BigDecimal getTotal() { return total; }
    public Cliente getCliente() { return cliente; }
    public Empleado getVendedor() { return vendedor; }
    public List<DetalleCotizacion> getDetalles() { return List.copyOf(detalles); }
}
