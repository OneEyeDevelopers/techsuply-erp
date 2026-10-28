package com.techsupply.erp.componentes.notificaciones;

public interface NotificadorSms {

    void enviar(String telefono, String texto);
}
