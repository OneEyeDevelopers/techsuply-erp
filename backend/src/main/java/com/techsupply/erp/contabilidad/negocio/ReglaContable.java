package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.comun.eventos.EventoContable;
import com.techsupply.erp.comun.eventos.PartidaContableEvento;
import java.util.List;

public interface ReglaContable {
    boolean soporta(EventoContable evento);
    List<PartidaContableEvento> generarPartidas(EventoContable evento);
}
