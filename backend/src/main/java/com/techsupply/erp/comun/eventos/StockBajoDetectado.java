package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record StockBajoDetectado(Long productoId, BigDecimal existencia, BigDecimal minimo,
        Instant ocurridoEn) implements EventoDominio {

    public StockBajoDetectado {
        if (productoId == null || existencia == null || minimo == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de stock bajo incompletos");
        }
    }

    public StockBajoDetectado(Long productoId, BigDecimal existencia, BigDecimal minimo) {
        this(productoId, existencia, minimo, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of(
                "productoId", productoId,
                "existencia", existencia,
                "minimo", minimo,
                "ocurridoEn", ocurridoEn);
    }

    public static StockBajoDetectado fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, StockBajoDetectado.class);
    }
}
