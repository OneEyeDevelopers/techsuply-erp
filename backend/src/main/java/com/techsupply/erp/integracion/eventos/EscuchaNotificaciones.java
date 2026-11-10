package com.techsupply.erp.integracion.eventos;

import com.techsupply.erp.comun.eventos.RecepcionConfirmada;
import com.techsupply.erp.comun.eventos.StockBajoDetectado;
import com.techsupply.erp.componentes.notificaciones.ServicioNotificaciones;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EscuchaNotificaciones {

    private final ServicioNotificaciones notificaciones;

    public EscuchaNotificaciones(ServicioNotificaciones notificaciones) {
        if (notificaciones == null) {
            throw new IllegalArgumentException("El servicio de notificaciones es obligatorio");
        }
        this.notificaciones = notificaciones;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alertarStockBajo(StockBajoDetectado evento) {
        notificaciones.notificar("inventario", "Stock bajo para el producto " + evento.productoId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void avisarRecepcion(RecepcionConfirmada evento) {
        notificaciones.notificar("compras", "Recepción confirmada " + evento.recepcionId());
    }
}
