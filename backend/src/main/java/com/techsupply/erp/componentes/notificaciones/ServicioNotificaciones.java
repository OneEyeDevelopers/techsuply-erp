package com.techsupply.erp.componentes.notificaciones;

import org.springframework.stereotype.Service;

@Service
public class ServicioNotificaciones {

    // private final NotificadorEmail email;
    private final NotificadorSms sms;
    private final NotificadorApp app;

    public ServicioNotificaciones(NotificadorSms sms, NotificadorApp app) {
        // this.email = required(email);
        this.sms = required(sms);
        this.app = required(app);
    }

    public void notificar(String destinoApp, String mensaje) {
        app.publicar(destinoApp, mensaje);
    }

    // public void enviarEmail(String destinatario, String asunto, String cuerpo) {
    //     email.enviar(destinatario, asunto, cuerpo);
    // }

    public void enviarSms(String telefono, String texto) {
        sms.enviar(telefono, texto);
    }

    private static <T> T required(T value) {
        if (value == null) {
            throw new IllegalArgumentException("El notificador es obligatorio");
        }
        return value;
    }
}
