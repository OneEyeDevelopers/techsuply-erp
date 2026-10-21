package com.techsupply.erp.reporteria.negocio;

import com.techsupply.erp.reporteria.dominio.DatosReporte;

public interface ExportadorReporte {
    byte[] exportar(DatosReporte datos);
}
