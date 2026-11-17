package com.techsupply.erp.componentes.notificaciones;

import org.springframework.stereotype.Component;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class NotificadorEmailSmtp implements NotificadorEmail {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(NotificadorEmailSmtp.class);
    private final JavaMailSender mailSender;

    public NotificadorEmailSmtp(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void enviar(String destinatario, String asunto, String cuerpo) {
        require(destinatario, "El destinatario es obligatorio");
        require(asunto, "El asunto es obligatorio");
        require(cuerpo, "El cuerpo es obligatorio");
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(destinatario);
        mensaje.setSubject(asunto);
        mensaje.setText(cuerpo);
        try {
            mailSender.send(mensaje);
        } catch (MailException exception) {
            LOGGER.warn("No se pudo enviar el correo a {}: servidor SMTP no disponible",
                    destinatario, exception);
        }
    }

    private static void require(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
