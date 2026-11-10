package com.techsupply.erp.ventas.dominio;

import com.techsupply.erp.maestra.dominio.RutaEntrega;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.CascadeType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;
import java.time.Instant;

@Entity
@Table(name = "envios")
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private EstadoEnvio estado;
    private String referenciaTransportista;
    private Instant fechaCreacion;
    @ManyToOne(optional = false)
    @JoinColumn(name = "orden_venta_id")
    private OrdenVenta ordenVenta;
    @ManyToOne
    @JoinColumn(name = "ruta_entrega_id")
    private RutaEntrega ruta;
    @OneToMany(mappedBy = "envio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HistorialEstadoEnvio> historial = new ArrayList<>();

    protected Envio() {
    }

    public Envio(Long id) { this.id = id; }

    public Envio(OrdenVenta ordenVenta, RutaEntrega ruta) {
        if (ordenVenta == null) {
            throw new IllegalArgumentException("La orden de venta es obligatoria");
        }
        this.ordenVenta = ordenVenta;
        this.ruta = ruta;
        this.estado = EstadoEnvio.PENDIENTE;
        this.fechaCreacion = Instant.now();
        historial.add(new HistorialEstadoEnvio(this, estado, fechaCreacion));
    }

    public void avanzarEstado(EstadoEnvio nuevo) {
        if (nuevo == null || nuevo == estado || estado == EstadoEnvio.ENTREGADO) {
            throw new IllegalArgumentException("Estado de envío inválido");
        }
        estado = nuevo;
        historial.add(new HistorialEstadoEnvio(this, nuevo, Instant.now()));
    }

    public Long getId() { return id; }
    public EstadoEnvio getEstado() { return estado; }
}
