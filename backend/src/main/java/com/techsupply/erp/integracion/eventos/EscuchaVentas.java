package com.techsupply.erp.integracion.eventos;

import com.techsupply.erp.comun.eventos.RemisionEmitida;
import com.techsupply.erp.ventas.api.VentasApi;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Automatiza el paso 7 del proceso 3.4 del SRS: al emitirse una remisión,
 * se genera inmediatamente su factura correspondiente en la misma transacción.
 */
@Component
public class EscuchaVentas {

    private final VentasApi ventasApi;

    public EscuchaVentas(VentasApi ventasApi) {
        this.ventasApi = ventasApi;
    }

    @EventListener
    @Order(20)
    @Transactional
    public void facturarAlEmitirRemision(RemisionEmitida evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento RemisionEmitida es obligatorio");
        }
        ventasApi.emitirFacturaDesdeRemision(evento.remisionId());
    }
}
