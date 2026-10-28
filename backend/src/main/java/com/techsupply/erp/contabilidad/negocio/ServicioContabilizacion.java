package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.contabilidad.dominio.Asiento;
import com.techsupply.erp.comun.eventos.EventoContable;

public class ServicioContabilizacion {

    private final FabricaAsientos fabricaAsientos;

    public ServicioContabilizacion(FabricaAsientos fabricaAsientos) {
        if (fabricaAsientos == null) {
            throw new IllegalArgumentException("La fábrica de asientos es obligatoria");
        }
        this.fabricaAsientos = fabricaAsientos;
    }

    public Asiento contabilizar(EventoContable evento) {
        return fabricaAsientos.crear(evento);
    }
}
