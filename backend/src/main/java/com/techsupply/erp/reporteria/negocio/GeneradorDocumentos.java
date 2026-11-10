package com.techsupply.erp.reporteria.negocio;

import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import org.springframework.stereotype.Service;

@Service
public class GeneradorDocumentos {

    private final GeneradorPdf generadorPdf;

    public GeneradorDocumentos(GeneradorPdf generadorPdf) {
        if (generadorPdf == null) {
            throw new IllegalArgumentException("El generador PDF es obligatorio");
        }
        this.generadorPdf = generadorPdf;
    }

    public byte[] generar(String plantilla, Object datos) {
        return generadorPdf.generar(plantilla, datos);
    }
}
