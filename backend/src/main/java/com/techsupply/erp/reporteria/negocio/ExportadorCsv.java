package com.techsupply.erp.reporteria.negocio;

import com.techsupply.erp.reporteria.dominio.DatosReporte;
import com.techsupply.erp.reporteria.dominio.ReporteTabular;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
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

    public byte[] exportarTabular(ReporteTabular reporte) {
        if (reporte == null) {
            throw new IllegalArgumentException("El reporte tabular es obligatorio");
        }
        List<String> lineas = new ArrayList<>();
        lineas.add(filaCsv(List.of("Reporte", reporte.clave() + " - " + reporte.titulo())));
        lineas.add(filaCsv(List.of("Fecha de generación", reporte.fechaGeneracion())));
        lineas.add(filaCsv(List.of("Usuario solicitante", reporte.usuario())));
        lineas.add(filaCsv(List.of("Parámetros", reporte.parametrosFormateados())));
        lineas.add("");
        lineas.add(filaCsv(reporte.columnas()));
        for (List<String> fila : reporte.filas()) {
            lineas.add(filaCsv(fila));
        }
        lineas.add("");
        lineas.add(filaCsv(List.of(reporte.leyenda())));
        String contenido = String.join("\n", lineas);
        return contenido.getBytes(StandardCharsets.UTF_8);
    }

    private static String filaCsv(List<String> celdas) {
        return celdas.stream()
                .map(c -> escapar(c == null ? "" : c))
                .collect(Collectors.joining(","));
    }

    private static String escapar(String valor) {
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}
