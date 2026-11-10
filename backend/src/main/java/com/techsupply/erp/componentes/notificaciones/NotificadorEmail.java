package com.techsupply.erp.componentes.notificaciones;

public interface NotificadorEmail {

    void enviar(String destinatario, String asunto, String cuerpo);
}
