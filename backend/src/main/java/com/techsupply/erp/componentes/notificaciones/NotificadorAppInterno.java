package com.techsupply.erp.componentes.notificaciones;

import org.springframework.stereotype.Component;

@Component
public class NotificadorAppInterno implements NotificadorApp {

    @Override
    public void publicar(String destino, String texto) {
        if (destino == null || destino.isBlank() || texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El destino y el texto son obligatorios");
        }
    }
}
