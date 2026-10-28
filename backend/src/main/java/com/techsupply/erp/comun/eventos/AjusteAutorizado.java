package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

public record AjusteAutorizado(Long ajusteId, Instant ocurridoEn) implements EventoDominio {

    public AjusteAutorizado {
        if (ajusteId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de ajuste autorizado incompletos");
        }
    }

    public AjusteAutorizado(Long ajusteId) {
        this(ajusteId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("ajusteId", ajusteId, "ocurridoEn", ocurridoEn);
    }

    public static AjusteAutorizado fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, AjusteAutorizado.class);
    }
}
