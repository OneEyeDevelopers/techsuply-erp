package com.techsupply.erp.componentes.notificaciones;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

class ServicioNotificacionesTest {

    @Test
    void persisteNotificacionAlEnviarEmail() {
        NotificadorEmail email = mock(NotificadorEmail.class);
        NotificadorSms sms = mock(NotificadorSms.class);
        NotificadorApp app = mock(NotificadorApp.class);
        NotificacionPort port = mock(NotificacionPort.class);
        ServicioNotificaciones servicio =
                new ServicioNotificaciones(email, sms, app, port);

        servicio.enviarEmail("a@test.com", "Aviso", "Contenido");

        verify(email).enviar("a@test.com", "Aviso", "Contenido");
        verify(port).guardar(any(EventoNotificacion.class));
    }

    @Test
    void notificaPorSmsYApp() {
        NotificadorEmail email = mock(NotificadorEmail.class);
        NotificadorSms sms = mock(NotificadorSms.class);
        NotificadorApp app = mock(NotificadorApp.class);
        NotificacionPort port = mock(NotificacionPort.class);
        ServicioNotificaciones servicio =
                new ServicioNotificaciones(email, sms, app, port);

        servicio.enviarSms("5551234", "Hola");
        servicio.notificar("inventario", "Stock bajo");

        verify(sms).enviar("5551234", "Hola");
        verify(app).publicar("inventario", "Stock bajo");
    }
}
