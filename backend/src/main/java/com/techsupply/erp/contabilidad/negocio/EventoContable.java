package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.comun.eventos.EventoDominio;
import com.techsupply.erp.contabilidad.dominio.OrigenAsiento;
import com.techsupply.erp.contabilidad.dominio.PartidaAsiento;
import com.techsupply.erp.contabilidad.dominio.PeriodoContable;
import com.techsupply.erp.seguridad.dominio.Usuario;
import java.time.Instant;
import java.util.List;

public record EventoContable(
        OrigenAsiento origen,
        Long origenId,
        String origenNumero,
        PeriodoContable periodo,
        Usuario usuario,
        Instant ocurridoEn,
        List<PartidaAsiento> partidas) implements EventoDominio {

    public EventoContable {
        if (origen == null || periodo == null || usuario == null || ocurridoEn == null
                || (origen == OrigenAsiento.MANUAL && origenId != null)
                || (origen != OrigenAsiento.MANUAL && origenId == null)
                || partidas == null || partidas.size() < 2) {
            throw new IllegalArgumentException("Evento contable incompleto o inválido");
        }
        partidas = List.copyOf(partidas);
    }
}
