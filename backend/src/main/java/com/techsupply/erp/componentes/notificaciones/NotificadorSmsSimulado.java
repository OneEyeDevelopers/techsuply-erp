package com.techsupply.erp.componentes.notificaciones;

import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class NotificadorSmsSimulado implements NotificadorSms {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(NotificadorSmsSimulado.class);
    private final NotificacionPort notificacionPort;

    public NotificadorSmsSimulado(NotificacionPort notificacionPort) {
        this.notificacionPort = notificacionPort;
    }

    @Override
    public void enviar(String telefono, String texto) {
        if (telefono == null || telefono.isBlank() || texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El teléfono y el texto son obligatorios");
        }
        LOGGER.info("SMS simulado enviado a {}: {}", telefono, texto);
        notificacionPort.guardar(new EventoNotificacion(
                CanalNotificacion.SMS, telefono, "SMS", texto));
    }
}
