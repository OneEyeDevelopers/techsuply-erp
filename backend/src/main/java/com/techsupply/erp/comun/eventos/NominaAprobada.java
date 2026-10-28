package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

public record NominaAprobada(Long nominaId, Instant ocurridoEn) implements EventoDominio {

    public NominaAprobada {
        if (nominaId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de nómina aprobada incompletos");
        }
    }

    public NominaAprobada(Long nominaId) {
        this(nominaId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("nominaId", nominaId, "ocurridoEn", ocurridoEn);
    }

    public static NominaAprobada fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, NominaAprobada.class);
    }
}
