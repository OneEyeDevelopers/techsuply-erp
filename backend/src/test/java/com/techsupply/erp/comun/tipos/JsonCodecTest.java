package com.techsupply.erp.comun.tipos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.techsupply.erp.comun.eventos.FacturaEmitida;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class JsonCodecTest {

    private final JsonCodec codec = new JsonCodec(new ObjectMapper().findAndRegisterModules());

    @Test
    void serializaYReconstruyeEventosSinAcoplarlosAlCodec() {
        Instant ocurridoEn = Instant.parse("2026-01-15T10:00:00Z");
        FacturaEmitida original = new FacturaEmitida(42L, ocurridoEn);

        String json = original.toJson(codec);
        FacturaEmitida reconstruida = FacturaEmitida.fromJson(json, codec);

        assertEquals(original, reconstruida);
        assertEquals(42L, original.toMap().get("facturaId"));
    }

    @Test
    void informaJsonInvalido() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> codec.fromJson("{invalido}", FacturaEmitida.class));

        assertEquals(
                "Error al deserializar desde JSON hacia FacturaEmitida",
                error.getMessage());
    }
}
