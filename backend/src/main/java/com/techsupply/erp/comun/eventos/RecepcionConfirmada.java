package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

public record RecepcionConfirmada(Long recepcionId, Instant ocurridoEn) implements EventoDominio {

    public RecepcionConfirmada {
        if (recepcionId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de recepción confirmada incompletos");
        }
    }

    public RecepcionConfirmada(Long recepcionId) {
        this(recepcionId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("recepcionId", recepcionId, "ocurridoEn", ocurridoEn);
    }

    public static RecepcionConfirmada fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, RecepcionConfirmada.class);
    }
}
