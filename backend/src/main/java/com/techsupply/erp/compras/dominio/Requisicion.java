package com.techsupply.erp.compras.dominio;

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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "requisiciones")
public class Requisicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String numero;
    private Instant fecha;
    @Enumerated(EnumType.STRING)
    private EstadoRequisicion estado;
    private String motivoRechazo;
    @ManyToOne(optional = false)
    @JoinColumn(name = "creada_por_usuario_id")
    private Usuario creadaPor;
    @OneToMany(mappedBy = "requisicion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleRequisicion> detalles = new ArrayList<>();

    protected Requisicion() {
    }

    public Requisicion(Long id) { this.id = id; }

    public Requisicion(String numero, Usuario creadaPor) {
        if (numero == null || numero.isBlank() || creadaPor == null) {
            throw new IllegalArgumentException("Datos de requisición incompletos");
        }
        this.numero = numero;
        this.creadaPor = creadaPor;
        this.fecha = Instant.now();
        this.estado = EstadoRequisicion.PENDIENTE;
    }

    public void agregarDetalle(DetalleRequisicion detalle) {
        if (estado != EstadoRequisicion.PENDIENTE || detalle == null) {
            throw new IllegalStateException("No se puede modificar la requisición");
        }
        detalle.asignarRequisicion(this);
        detalles.add(detalle);
    }

    public void aprobar(Usuario usuario) {
        validarUsuario(usuario);
        if (estado != EstadoRequisicion.PENDIENTE || detalles.isEmpty()) {
            throw new IllegalStateException("La requisición no está lista para aprobarse");
        }
        estado = EstadoRequisicion.APROBADA;
    }

    public void rechazar(Usuario usuario, String motivo) {
        validarUsuario(usuario);
        if (estado != EstadoRequisicion.PENDIENTE || motivo == null || motivo.isBlank()) {
            throw new IllegalStateException("La requisición no puede rechazarse");
        }
        estado = EstadoRequisicion.RECHAZADA;
        motivoRechazo = motivo;
    }

    public OrdenCompra convertirEnOrden() {
        if (estado != EstadoRequisicion.APROBADA || detalles.isEmpty()) {
            throw new IllegalStateException("La requisición no puede convertirse en orden");
        }
        OrdenCompra orden = new OrdenCompra(numero);
        detalles.forEach(detalle -> orden.agregarDetalle(new DetalleOC(detalle.getProducto(),
                detalle.getCantidad(), detalle.getProducto().getPrecio(), detalle.getProducto().getTasaIva())));
        estado = EstadoRequisicion.CONVERTIDA;
        return orden;
    }

    private void validarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario es obligatorio");
        }
    }

    public Long getId() { return id; }
    public EstadoRequisicion getEstado() { return estado; }
    public List<DetalleRequisicion> getDetalles() { return List.copyOf(detalles); }
}
