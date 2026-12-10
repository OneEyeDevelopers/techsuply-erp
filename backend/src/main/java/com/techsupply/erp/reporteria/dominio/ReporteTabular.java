package com.techsupply.erp.reporteria.dominio;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public record ReporteTabular(
        String clave,
        String titulo,
        String fechaGeneracion,
        String usuario,
        Map<String, String> parametros,
        List<String> columnas,
        List<List<String>> filas,
        String leyenda) {

    public static final String LEYENDA_OFICIAL = "Documento interno sin validez fiscal";

    public ReporteTabular {
        if (clave == null || clave.isBlank() || titulo == null || titulo.isBlank()
                || fechaGeneracion == null || fechaGeneracion.isBlank()
                || usuario == null || usuario.isBlank()
                || columnas == null || columnas.isEmpty() || filas == null) {
            throw new IllegalArgumentException("Metadatos o estructura del reporte incompletos");
        }
        parametros = parametros == null
                ? Map.of()
                : Collections.unmodifiableMap(new TreeMap<>(parametros));
        columnas = List.copyOf(columnas);
        filas = filas.stream().map(List::copyOf).toList();
        leyenda = (leyenda == null || leyenda.isBlank()) ? LEYENDA_OFICIAL : leyenda;
    }

    public String parametrosFormateados() {
        if (parametros.isEmpty()) {
            return "Sin filtros adicionales";
        }
        return parametros.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(", "));
    }

    public Map<String, Object> aModeloPlantilla() {
        Map<String, Object> modelo = new TreeMap<>();
        modelo.put("clave", clave);
        modelo.put("titulo", titulo);
        modelo.put("fechaGeneracion", fechaGeneracion);
        modelo.put("usuario", usuario);
        modelo.put("parametros", parametros);
        modelo.put("parametrosTexto", parametrosFormateados());
        modelo.put("columnas", columnas);
        modelo.put("filas", filas);
        modelo.put("leyenda", leyenda);
        return modelo;
    }
}
