package com.techsupply.erp.integracion.eventos;

import com.techsupply.erp.comun.eventos.StockBajoDetectado;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EscuchaCompras {

    @EventListener
    public void crearRequisicion(StockBajoDetectado evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento es obligatorio");
        }
    }
}
