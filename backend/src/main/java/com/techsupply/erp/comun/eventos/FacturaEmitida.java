package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

public record FacturaEmitida(Long facturaId, Instant ocurridoEn) implements EventoDominio {

    public FacturaEmitida {
        if (facturaId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de factura emitida incompletos");
        }
    }

    public FacturaEmitida(Long facturaId) {
        this(facturaId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("facturaId", facturaId, "ocurridoEn", ocurridoEn);
    }

    public static FacturaEmitida fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, FacturaEmitida.class);
    }
}
