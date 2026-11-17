package com.techsupply.erp.componentes.notificaciones;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ServicioNotificacionesAsync {

    private final NotificadorEmail email;
    private final NotificadorSms sms;
    private final NotificadorApp app;
    private final NotificacionPort repositorio;

    public ServicioNotificacionesAsync(NotificadorSms sms,
            NotificadorApp app, NotificadorEmail email,
            NotificacionPort repositorio) {
        this.email = email;
        this.sms = sms;
        this.app = app;
        this.repositorio = repositorio;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void procesar(EventoNotificacion evento) {
        switch (evento.canal()) {
            case EMAIL -> {
                email.enviar(evento.destinatario(), evento.asunto(), evento.cuerpo());
                repositorio.guardar(evento);
            }
            case SMS -> sms.enviar(evento.destinatario(), evento.cuerpo());
            case APP -> app.publicar(evento.destinatario(), evento.cuerpo());
        }
    }
}
