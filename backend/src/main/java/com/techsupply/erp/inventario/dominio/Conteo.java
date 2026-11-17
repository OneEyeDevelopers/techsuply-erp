package com.techsupply.erp.inventario.dominio;

import com.techsupply.erp.maestra.dominio.Almacen;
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
import jakarta.persistence.Column;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "conteos")
public class Conteo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private LocalDate fecha;
    private String claseAbc;
    @Enumerated(EnumType.STRING)
    private EstadoConteo estado;
    @ManyToOne(optional = false)
    @JoinColumn(name = "almacen_id")
    private Almacen almacen;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "conteo_id")
    private List<DetalleConteo> detalles = new ArrayList<>();
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    protected Conteo() {
    }

    public Conteo(String numero, LocalDate fecha, String claseAbc, Almacen almacen) {
        if (numero == null || numero.isBlank() || fecha == null || almacen == null
                || claseAbc == null || !claseAbc.matches("[ABC]")) {
            throw new IllegalArgumentException("Datos de conteo incompletos o inválidos");
        }
        this.numero = numero;
        this.fecha = fecha;
        this.claseAbc = claseAbc;
        this.almacen = almacen;
        this.estado = EstadoConteo.PROGRAMADO;
    }

    public Conteo(String numero, LocalDate fecha, String claseAbc, Almacen almacen,
            Long usuarioId) {
        this(numero, fecha, claseAbc, almacen);
        if (usuarioId == null) {
            throw new IllegalArgumentException("El usuario responsable es obligatorio");
        }
        this.usuarioId = usuarioId;
    }

    public void agregarDetalle(DetalleConteo detalle) {
        if (estado == EstadoConteo.CERRADO || detalle == null) {
            throw new IllegalStateException("No se puede modificar el conteo");
        }
        detalles.add(detalle);
    }

    public void capturar() {
        if (estado != EstadoConteo.PROGRAMADO) {
            throw new IllegalStateException("El conteo no está programado");
        }
        if (detalles.isEmpty() || detalles.stream().anyMatch(detalle -> !detalle.estaCapturado())) {
            throw new IllegalStateException("Todos los detalles deben estar capturados");
        }
        estado = EstadoConteo.CAPTURADO;
    }

    public void cerrar() {
        if (estado != EstadoConteo.CAPTURADO) {
            throw new IllegalStateException("Solo se puede cerrar un conteo capturado");
        }
        estado = EstadoConteo.CERRADO;
    }

    public EstadoConteo getEstado() { return estado; }
    public List<DetalleConteo> getDetalles() { return List.copyOf(detalles); }
    public Long getUsuarioId() { return usuarioId; }
}
