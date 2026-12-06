package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import java.time.Instant;
import java.util.Map;

/**
 * Evento publicado al registrar una devolución a proveedor. Contabilidad lo
 * consume para cancelar la parte proporcional de la cuenta por pagar y Ventas
 * no interviene; Inventario ya aplicó la salida dentro de la transacción.
 */
public record DevolucionRegistrada(Long devolucionId, Instant ocurridoEn) implements EventoDominio {

    public DevolucionRegistrada {
        if (devolucionId == null || ocurridoEn == null) {
            throw new IllegalArgumentException("Datos de devolución incompletos");
        }
    }

    public DevolucionRegistrada(Long devolucionId) {
        this(devolucionId, Instant.now());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("devolucionId", devolucionId, "ocurridoEn", ocurridoEn);
    }

    public static DevolucionRegistrada fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, DevolucionRegistrada.class);
    }
}
