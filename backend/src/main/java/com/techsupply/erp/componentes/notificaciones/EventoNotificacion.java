package com.techsupply.erp.componentes.notificaciones;

public record EventoNotificacion(CanalNotificacion canal, String destinatario, String asunto,
        String cuerpo) {
    public EventoNotificacion {
        if (canal == null || destinatario == null || destinatario.isBlank()
                || cuerpo == null || cuerpo.isBlank()) {
            throw new IllegalArgumentException("Datos de notificación incompletos");
        }
    }
}
