package com.techsupply.erp.reporteria.negocio;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techsupply.erp.reporteria.dominio.DatosReporte;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ExportadorReportesTest {

    @Test
    void exportaCsv() {
        ExportadorCsv exportador = new ExportadorCsv();
        DatosReporte datos = new DatosReporte(
                "inventario",
                Map.of("producto", "Laptop", "cantidad", 3));

        byte[] resultado = exportador.exportar(datos);

        assertNotNull(resultado);
        assertThrows(IllegalArgumentException.class,
                () -> exportador.exportar(null));
    }

    @Test
    void exportaPdfMedianteGeneradorMock() {
        byte[] esperado = "%PDF-1.4".getBytes(StandardCharsets.UTF_8);
        ExportadorPdf exportador = new ExportadorPdf(
                (plantilla, modelo) -> esperado);
        DatosReporte datos = new DatosReporte(
                "factura",
                Map.of("numero", "FAC-000001"));

        assertArrayEquals(esperado, exportador.exportar(datos));
    }
}
