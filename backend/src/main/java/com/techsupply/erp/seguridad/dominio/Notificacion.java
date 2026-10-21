package com.techsupply.erp.seguridad.dominio;

import com.techsupply.erp.componentes.notificaciones.CanalNotificacion;
import com.techsupply.erp.componentes.notificaciones.EstadoNotificacion;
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
@Table(name = "notificaciones")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private CanalNotificacion canal;
    @Column(name = "destinatario_externo")
    private String destinatarioExterno;
    private String asunto;
    private String cuerpo;
    @Enumerated(EnumType.STRING)
    private EstadoNotificacion estado;
    @Column(name = "fecha_creacion")
    private Instant fechaCreacion;
    @Column(name = "fecha_envio")
    private Instant fechaEnvio;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "rol_id")
    private Rol rol;

    protected Notificacion() {
    }

    public Notificacion(CanalNotificacion canal, String destinatarioExterno, String asunto,
            String cuerpo, Usuario usuario, Rol rol) {
        if (canal == null || asunto == null || asunto.isBlank() || cuerpo == null) {
            throw new IllegalArgumentException("Datos de notificación incompletos");
        }
        if (usuario == null && rol == null && (destinatarioExterno == null
                || destinatarioExterno.isBlank())) {
            throw new IllegalArgumentException("Debe existir un destinatario");
        }
        this.canal = canal;
        this.destinatarioExterno = destinatarioExterno;
        this.asunto = asunto;
        this.cuerpo = cuerpo;
        this.usuario = usuario;
        this.rol = rol;
        this.estado = EstadoNotificacion.PENDIENTE;
        this.fechaCreacion = Instant.now();
    }

    public void marcarEnviada() {
        validarPendiente();
        estado = EstadoNotificacion.ENVIADA;
        fechaEnvio = Instant.now();
    }

    public void marcarLeida() {
        if (estado != EstadoNotificacion.ENVIADA) {
            throw new IllegalStateException("Solo se puede leer una notificación enviada");
        }
        estado = EstadoNotificacion.LEIDA;
    }

    private void validarPendiente() {
        if (estado != EstadoNotificacion.PENDIENTE) {
            throw new IllegalStateException("La notificación ya fue procesada");
        }
    }

    public EstadoNotificacion getEstado() { return estado; }
    public Instant getFechaCreacion() { return fechaCreacion; }
    public Instant getFechaEnvio() { return fechaEnvio; }
    public Usuario getUsuario() { return usuario; }
    public Rol getRol() { return rol; }
}
