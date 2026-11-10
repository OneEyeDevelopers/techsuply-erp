package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record EventoContable(
        String origen,
        Long origenId,
        String origenNumero,
        Long periodoId,
        Long usuarioId,
        Instant ocurridoEn,
        List<PartidaContableEvento> partidas) implements EventoDominio {

    public EventoContable {
        if (origen == null || origen.isBlank() || ocurridoEn == null || periodoId == null
                || usuarioId == null || (origen.equals("MANUAL") && origenId != null)
                || (!origen.equals("MANUAL") && origenId == null)
                || partidas == null || partidas.size() < 2) {
            throw new IllegalArgumentException("Evento contable incompleto o inválido");
        }
        partidas = List.copyOf(partidas);
    }

    @Override
    public Map<String, Object> toMap() {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("origen", origen);
        valores.put("origenId", origenId);
        valores.put("origenNumero", origenNumero);
        valores.put("periodoId", periodoId);
        valores.put("usuarioId", usuarioId);
        valores.put("ocurridoEn", ocurridoEn);
        valores.put("partidas", partidas);
        return valores;
    }

    public static EventoContable fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, EventoContable.class);
    }
}
