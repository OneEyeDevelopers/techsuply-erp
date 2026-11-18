package com.techsupply.erp.componentes.notificaciones;

import org.springframework.stereotype.Service;

@Service
public class ServicioNotificaciones {

    private final NotificadorEmail email;
    private final NotificadorSms sms;
    private final NotificadorApp app;
    private final NotificacionPort repositorio;

    public ServicioNotificaciones(NotificadorEmail email, NotificadorSms sms,
            NotificadorApp app, NotificacionPort repositorio) {
        this.email = required(email);
        this.sms = required(sms);
        this.app = required(app);
        this.repositorio = required(repositorio);
    }

    public void notificar(String destinoApp, String mensaje) {
        app.publicar(destinoApp, mensaje);
    }

    public void enviarEmail(String destinatario, String asunto, String cuerpo) {
        email.enviar(destinatario, asunto, cuerpo);
        repositorio.guardar(new EventoNotificacion(
                CanalNotificacion.EMAIL, destinatario, asunto, cuerpo));
    }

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
