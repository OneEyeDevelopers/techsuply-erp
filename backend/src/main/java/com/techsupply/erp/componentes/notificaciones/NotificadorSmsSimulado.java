package com.techsupply.erp.componentes.notificaciones;

import org.springframework.stereotype.Component;

@Component
public class NotificadorSmsSimulado implements NotificadorSms {

    @Override
    public void enviar(String telefono, String texto) {
        if (telefono == null || telefono.isBlank() || texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El teléfono y el texto son obligatorios");
        }
    }
}
