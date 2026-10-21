package com.techsupply.erp.reporteria.negocio;

import com.techsupply.erp.reporteria.dominio.DatosReporte;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class ExportadorCsv implements ExportadorReporte {

    @Override
    public byte[] exportar(DatosReporte datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Los datos del reporte son obligatorios");
        }
        String contenido = datos.datos().entrySet().stream()
                .map(entry -> escapar(entry.getKey()) + "," + escapar(String.valueOf(entry.getValue())))
                .collect(Collectors.joining("\n"));
        return contenido.getBytes(StandardCharsets.UTF_8);
    }

    private static String escapar(String valor) {
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}
