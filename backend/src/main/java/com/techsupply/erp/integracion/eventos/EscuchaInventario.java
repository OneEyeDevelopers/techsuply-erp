package com.techsupply.erp.integracion.eventos;

import com.techsupply.erp.comun.eventos.EventoDominio;
import com.techsupply.erp.comun.eventos.OrdenConfirmada;
import com.techsupply.erp.comun.eventos.RecepcionConfirmada;
import com.techsupply.erp.comun.eventos.RemisionEmitida;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EscuchaInventario {

    @EventListener
    public void recibir(RecepcionConfirmada evento) {
        require(evento);
    }

    @EventListener
    public void reservar(OrdenConfirmada evento) {
        require(evento);
    }

    @EventListener
    public void despachar(RemisionEmitida evento) {
        require(evento);
    }

    private static void require(EventoDominio evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento es obligatorio");
        }
    }
}
