package com.techsupply.erp.reporteria.dominio;

import java.util.Map;

public record DatosReporte(String nombre, Map<String, ?> datos) {

    public DatosReporte {
        if (nombre == null || nombre.isBlank() || datos == null) {
            throw new IllegalArgumentException("Datos de reporte incompletos");
        }
        datos = Map.copyOf(datos);
    }
}
