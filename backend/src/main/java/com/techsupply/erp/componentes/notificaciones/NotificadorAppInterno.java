package com.techsupply.erp.componentes.notificaciones;

import org.springframework.stereotype.Component;

@Component
public class NotificadorAppInterno implements NotificadorApp {

    private final NotificacionPort notificacionPort;

    public NotificadorAppInterno(NotificacionPort notificacionPort) {
        this.notificacionPort = notificacionPort;
    }

    @Override
    public void publicar(String destino, String texto) {
        if (destino == null || destino.isBlank() || texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El destino y el texto son obligatorios");
        }
        notificacionPort.guardar(new EventoNotificacion(
                CanalNotificacion.APP, destino, "Notificación interna", texto));
    }
}
