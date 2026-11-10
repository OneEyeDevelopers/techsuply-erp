package com.techsupply.erp.comun.excepciones;

import com.techsupply.erp.comun.tipos.JsonCodec;
import com.techsupply.erp.comun.tipos.JsonConvertible;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> erroresPorCampo) implements JsonConvertible {

    @Override
    public Map<String, Object> toMap() {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("timestamp", timestamp);
        valores.put("status", status);
        valores.put("error", error);
        valores.put("message", message);
        valores.put("path", path);
        valores.put("erroresPorCampo", erroresPorCampo);
        return valores;
    }

    public static ErrorResponse fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, ErrorResponse.class);
    }
}
