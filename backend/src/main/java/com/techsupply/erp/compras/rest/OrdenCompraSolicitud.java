package com.techsupply.erp.compras.rest;

import com.techsupply.erp.comun.tipos.JsonCodec;
import com.techsupply.erp.comun.tipos.JsonConvertible;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record OrdenCompraSolicitud(@NotNull Long requisicionId) implements JsonConvertible {

    @Override
    public Map<String, Object> toMap() {
        return Map.of("requisicionId", requisicionId);
    }

    public static OrdenCompraSolicitud fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, OrdenCompraSolicitud.class);
    }
}
