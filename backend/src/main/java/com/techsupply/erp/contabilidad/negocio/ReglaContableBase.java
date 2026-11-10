package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.comun.eventos.EventoContable;
import com.techsupply.erp.comun.eventos.PartidaContableEvento;
import com.techsupply.erp.contabilidad.dominio.OrigenAsiento;
import java.util.List;

abstract class ReglaContableBase implements ReglaContable {

    private final OrigenAsiento origen;

    protected ReglaContableBase(OrigenAsiento origen) {
        this.origen = origen;
    }

    @Override
    public boolean soporta(EventoContable evento) {
        return evento != null && OrigenAsiento.valueOf(evento.origen()) == origen;
    }

    @Override
    public List<PartidaContableEvento> generarPartidas(EventoContable evento) {
        if (!soporta(evento)) {
            throw new IllegalArgumentException("La regla no soporta el evento recibido");
        }
        return evento.partidas();
    }
}
