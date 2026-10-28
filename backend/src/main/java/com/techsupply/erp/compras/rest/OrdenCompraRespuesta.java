package com.techsupply.erp.compras.rest;

import com.techsupply.erp.compras.dominio.EstadoOrdenCompra;
import com.techsupply.erp.comun.tipos.JsonCodec;
import com.techsupply.erp.comun.tipos.JsonConvertible;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public record OrdenCompraRespuesta(
        Long id,
        String numero,
        Instant fecha,
        EstadoOrdenCompra estado,
        BigDecimal total) implements JsonConvertible {

    @Override
    public Map<String, Object> toMap() {
        Map<String, Object> valores = new LinkedHashMap<>();
        valores.put("id", id);
        valores.put("numero", numero);
        valores.put("fecha", fecha);
        valores.put("estado", estado);
        valores.put("total", total);
        return valores;
    }

    public static OrdenCompraRespuesta fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, OrdenCompraRespuesta.class);
    }
}
