package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

public record OrdenCompraEmitida(Long ordenId, Instant ocurridoEn) implements EventoDominio {

    public OrdenCompraEmitida {
        if (ordenId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de orden de compra emitida incompletos");
        }
    }

    public OrdenCompraEmitida(Long ordenId) {
        this(ordenId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("ordenId", ordenId, "ocurridoEn", ocurridoEn);
    }

    public static OrdenCompraEmitida fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, OrdenCompraEmitida.class);
    }
}
