package com.techsupply.erp.comun.eventos;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class PublicadorEventos {

    private final ApplicationEventPublisher publicador;

    public PublicadorEventos(ApplicationEventPublisher publicador) {
        if (publicador == null) {
            throw new IllegalArgumentException("El publicador de eventos es obligatorio");
        }
        this.publicador = publicador;
    }

    public void publicar(EventoDominio evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento es obligatorio");
        }
        publicador.publishEvent(evento);
    }
}
