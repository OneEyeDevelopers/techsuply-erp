package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

public record PeriodoCerrado(
        Long periodoId,
        int anio,
        int mes,
        Long cerradoPorUsuarioId,
        Instant ocurridoEn) implements EventoDominio {

    public PeriodoCerrado {
        if (periodoId == null || anio < 1 || mes < 1 || mes > 12
                || cerradoPorUsuarioId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de periodo cerrado incompletos");
        }
    }

    public PeriodoCerrado(Long periodoId, int anio, int mes, Long cerradoPorUsuarioId) {
        this(periodoId, anio, mes, cerradoPorUsuarioId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of(
                "periodoId", periodoId,
                "anio", anio,
                "mes", mes,
                "cerradoPorUsuarioId", cerradoPorUsuarioId,
                "ocurridoEn", ocurridoEn);
    }

    public static PeriodoCerrado fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, PeriodoCerrado.class);
    }
}
