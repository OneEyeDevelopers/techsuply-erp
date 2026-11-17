package com.techsupply.erp.seguridad.datos;

import com.techsupply.erp.componentes.notificaciones.EventoNotificacion;
import com.techsupply.erp.componentes.notificaciones.NotificacionPort;
import com.techsupply.erp.seguridad.dominio.Notificacion;
import org.springframework.stereotype.Component;

@Component
public class NotificacionAdapter implements NotificacionPort {
    private final NotificacionRepository repository;
    public NotificacionAdapter(NotificacionRepository repository) { this.repository = repository; }
    @Override
    public void guardar(EventoNotificacion evento) {
        Notificacion notificacion = new Notificacion(
                evento.canal(),
                evento.destinatario(),
                evento.asunto() == null ? "Notificación" : evento.asunto(),
                evento.cuerpo(),
                null,
                null);
        notificacion.marcarEnviada();
        repository.save(notificacion);
    }
}
