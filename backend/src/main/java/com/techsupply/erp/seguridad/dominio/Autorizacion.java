package com.techsupply.erp.seguridad.dominio;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.time.Instant;

@Entity
@Table(name = "autorizaciones")
public class Autorizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private AccionAutorizable accion;
    @Column(name = "entidad_tipo")
    private String entidadTipo;
    @Column(name = "entidad_id")
    private Long entidadId;
    @Enumerated(EnumType.STRING)
    private EstadoAutorizacion estado;
    private String motivo;
    @Column(name = "fecha_solicitud")
    private Instant fechaSolicitud;
    @Column(name = "fecha_resolucion")
    private Instant fechaResolucion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitado_por_usuario_id")
    private Usuario solicitadaPor;

    @ManyToOne
    @JoinColumn(name = "autorizado_por_usuario_id")
    private Usuario autorizadaPor;

    protected Autorizacion() {
    }

    public Autorizacion(AccionAutorizable accion, String entidadTipo, Long entidadId,
            String motivo, Usuario solicitadaPor) {
        if (accion == null || entidadTipo == null || entidadTipo.isBlank()
                || entidadId == null || solicitadaPor == null) {
            throw new IllegalArgumentException("Datos de autorización incompletos");
        }
        this.accion = accion;
        this.entidadTipo = entidadTipo;
        this.entidadId = entidadId;
        this.motivo = motivo;
        this.solicitadaPor = solicitadaPor;
        this.estado = EstadoAutorizacion.PENDIENTE;
        this.fechaSolicitud = Instant.now();
    }

    public void autorizar(Usuario usuario) {
        validarPendiente();
        validarSegregacion(usuario);
        estado = EstadoAutorizacion.AUTORIZADA;
        autorizadaPor = usuario;
        fechaResolucion = Instant.now();
    }

    public void rechazar(Usuario usuario, String motivo) {
        validarPendiente();
        validarSegregacion(usuario);
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de rechazo es obligatorio");
        }
        estado = EstadoAutorizacion.RECHAZADA;
        autorizadaPor = usuario;
        this.motivo = motivo;
        fechaResolucion = Instant.now();
    }

    public void validarSegregacion() {
        if (autorizadaPor != null && autorizadaPor == solicitadaPor) {
            throw new IllegalStateException("El autorizador debe ser distinto del solicitante");
        }
    }

    private void validarSegregacion(Usuario usuario) {
        if (usuario == null || usuario == solicitadaPor
                || (usuario.getId() != null && usuario.getId().equals(solicitadaPor.getId()))) {
            throw new IllegalArgumentException("El autorizador debe ser distinto del solicitante");
        }
    }

    private void validarPendiente() {
        if (estado != EstadoAutorizacion.PENDIENTE) {
            throw new IllegalStateException("La autorización ya fue resuelta");
        }
    }

    public EstadoAutorizacion getEstado() { return estado; }
    public Usuario getSolicitadaPor() { return solicitadaPor; }
    public Usuario getAutorizadaPor() { return autorizadaPor; }
    public Instant getFechaSolicitud() { return fechaSolicitud; }
    public Instant getFechaResolucion() { return fechaResolucion; }
}
