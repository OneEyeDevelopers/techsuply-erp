package com.techsupply.erp.integracion.eventos;

import com.techsupply.erp.comun.eventos.EventoDominio;
import com.techsupply.erp.comun.eventos.FacturaEmitida;
import com.techsupply.erp.comun.eventos.NominaAprobada;
import com.techsupply.erp.comun.eventos.NominaPagada;
import com.techsupply.erp.comun.eventos.PagoRegistrado;
import com.techsupply.erp.comun.eventos.RecepcionConfirmada;
import com.techsupply.erp.comun.eventos.RemisionEmitida;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EscuchaContabilidad {

    @EventListener
    public void contabilizarRecepcion(RecepcionConfirmada evento) {
        require(evento);
    }

    @EventListener
    public void contabilizarRemision(RemisionEmitida evento) {
        require(evento);
    }

    @EventListener
    public void contabilizarFactura(FacturaEmitida evento) {
        require(evento);
    }

    @EventListener
    public void contabilizarPago(PagoRegistrado evento) {
        require(evento);
    }

    @EventListener
    public void contabilizarNominaAprobada(NominaAprobada evento) {
        require(evento);
    }

    @EventListener
    public void contabilizarNominaPagada(NominaPagada evento) {
        require(evento);
    }

    private static void require(EventoDominio evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento es obligatorio");
        }
    }
}
