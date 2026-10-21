package com.techsupply.erp.componentes.reporteria;

public interface GeneradorPdf {

    byte[] generar(String plantilla, Object modelo);
}
