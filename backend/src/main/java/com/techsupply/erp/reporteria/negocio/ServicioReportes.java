package com.techsupply.erp.reporteria.negocio;

import com.techsupply.erp.reporteria.dominio.DatosReporte;

public class ServicioReportes {

    private final ExportadorReporte exportador;

    public ServicioReportes(ExportadorReporte exportador) {
        if (exportador == null) {
            throw new IllegalArgumentException("El exportador de reportes es obligatorio");
        }
        this.exportador = exportador;
    }

    public byte[] exportar(DatosReporte datos) {
        return exportador.exportar(datos);
    }
}
