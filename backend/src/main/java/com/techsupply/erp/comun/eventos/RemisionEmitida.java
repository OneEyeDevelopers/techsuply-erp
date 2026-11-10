package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

public record RemisionEmitida(Long remisionId, Long ordenId, Instant ocurridoEn) implements EventoDominio {

    public RemisionEmitida {
        if (remisionId == null || ordenId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de remisión emitida incompletos");
        }
    }

    public RemisionEmitida(Long remisionId, Long ordenId) {
        this(remisionId, ordenId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("remisionId", remisionId, "ordenId", ordenId, "ocurridoEn", ocurridoEn);
    }

    public static RemisionEmitida fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, RemisionEmitida.class);
    }
}
