package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

public record OrdenConfirmada(Long ordenId, Instant ocurridoEn) implements EventoDominio {

    public OrdenConfirmada {
        if (ordenId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de orden confirmada incompletos");
        }
    }

    public OrdenConfirmada(Long ordenId) {
        this(ordenId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("ordenId", ordenId, "ocurridoEn", ocurridoEn);
    }

    public static OrdenConfirmada fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, OrdenConfirmada.class);
    }
}
