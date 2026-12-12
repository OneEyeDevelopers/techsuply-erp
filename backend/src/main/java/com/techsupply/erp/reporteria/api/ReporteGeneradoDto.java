package com.techsupply.erp.reporteria.api;

import java.util.List;
import java.util.Map;

public record ReporteGeneradoDto(
        String clave,
        String titulo,
        String fechaGeneracion,
        String usuario,
        Map<String, String> parametros,
        List<String> columnas,
        List<List<String>> filas,
        String leyenda) {
}
