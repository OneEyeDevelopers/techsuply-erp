package com.techsupply.erp.reporteria.negocio;

import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import com.techsupply.erp.reporteria.dominio.DatosReporte;
import com.techsupply.erp.reporteria.dominio.ReporteTabular;

public class ExportadorPdf implements ExportadorReporte {

    public static final String PLANTILLA_TABULAR = "reporte-tabular";

    private final GeneradorPdf generador;

    public ExportadorPdf(GeneradorPdf generador) {
        if (generador == null) {
            throw new IllegalArgumentException("El generador PDF es obligatorio");
        }
        this.generador = generador;
    }

    @Override
    public byte[] exportar(DatosReporte datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Los datos del reporte son obligatorios");
        }
        return generador.generar(datos.nombre(), datos.datos());
    }

    public byte[] exportarTabular(ReporteTabular reporte) {
        if (reporte == null) {
            throw new IllegalArgumentException("El reporte tabular es obligatorio");
        }
        return generador.generar(PLANTILLA_TABULAR, reporte.aModeloPlantilla());
    }
}
