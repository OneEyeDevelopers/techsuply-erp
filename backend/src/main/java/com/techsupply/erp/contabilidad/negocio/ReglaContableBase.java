package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.contabilidad.dominio.OrigenAsiento;
import com.techsupply.erp.contabilidad.dominio.PartidaAsiento;
import java.util.List;

abstract class ReglaContableBase implements ReglaContable {

    private final OrigenAsiento origen;

    protected ReglaContableBase(OrigenAsiento origen) {
        this.origen = origen;
    }

    @Override
    public boolean soporta(EventoContable evento) {
        return evento != null && evento.origen() == origen;
    }

    @Override
    public List<PartidaAsiento> generarPartidas(EventoContable evento) {
        if (!soporta(evento)) {
            throw new IllegalArgumentException("La regla no soporta el evento recibido");
        }
        return evento.partidas();
    }
}
