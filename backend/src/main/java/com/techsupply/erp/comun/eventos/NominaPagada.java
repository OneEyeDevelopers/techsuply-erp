package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

public record NominaPagada(Long nominaId, Instant ocurridoEn) implements EventoDominio {

    public NominaPagada {
        if (nominaId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de nómina pagada incompletos");
        }
    }

    public NominaPagada(Long nominaId) {
        this(nominaId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("nominaId", nominaId, "ocurridoEn", ocurridoEn);
    }

    public static NominaPagada fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, NominaPagada.class);
    }
}
