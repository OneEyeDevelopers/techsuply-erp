package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.contabilidad.dominio.PartidaAsiento;
import java.util.List;

public interface ReglaContable {
    boolean soporta(EventoContable evento);
    List<PartidaAsiento> generarPartidas(EventoContable evento);
}
