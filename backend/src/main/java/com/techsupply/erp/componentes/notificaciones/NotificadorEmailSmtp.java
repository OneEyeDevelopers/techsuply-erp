package com.techsupply.erp.componentes.notificaciones;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NotificadorEmailSmtp implements NotificadorEmail {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(NotificadorEmailSmtp.class);

    @Override
    public void enviar(String destinatario, String asunto, String cuerpo) {
        require(destinatario, "El destinatario es obligatorio");
        require(asunto, "El asunto es obligatorio");
        require(cuerpo, "El cuerpo es obligatorio");

        // SMTP deshabilitado: no se crea JavaMailSender ni se intenta conexión.
        LOGGER.info("Correo simulado a {}: {} - {}", destinatario, asunto, cuerpo);
    }

    private static void require(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
