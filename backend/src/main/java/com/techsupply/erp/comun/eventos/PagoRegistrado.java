package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

public record PagoRegistrado(Long pagoId, Instant ocurridoEn) implements EventoDominio {

    public PagoRegistrado {
        if (pagoId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de pago registrado incompletos");
        }
    }

    public PagoRegistrado(Long pagoId) {
        this(pagoId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("pagoId", pagoId, "ocurridoEn", ocurridoEn);
    }

    public static PagoRegistrado fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, PagoRegistrado.class);
    }
}
