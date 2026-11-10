package com.techsupply.erp.reporteria.dominio;

import com.techsupply.erp.comun.tipos.JsonCodec;
import com.techsupply.erp.comun.tipos.JsonConvertible;
import java.util.Map;

public record DatosReporte(String nombre, Map<String, ?> datos) implements JsonConvertible {

    public DatosReporte {
        if (nombre == null || nombre.isBlank() || datos == null) {
            throw new IllegalArgumentException("Datos de reporte incompletos");
        }
        datos = Map.copyOf(datos);
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("nombre", nombre, "datos", datos);
    }

    public static DatosReporte fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, DatosReporte.class);
    }
}
