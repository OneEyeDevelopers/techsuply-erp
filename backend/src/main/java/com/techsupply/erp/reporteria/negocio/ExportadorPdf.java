package com.techsupply.erp.reporteria.negocio;

import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import com.techsupply.erp.reporteria.dominio.DatosReporte;
import java.nio.charset.StandardCharsets;

public class ExportadorPdf implements ExportadorReporte {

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
}
