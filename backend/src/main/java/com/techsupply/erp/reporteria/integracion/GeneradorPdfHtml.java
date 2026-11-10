package com.techsupply.erp.reporteria.integracion;

import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import org.springframework.stereotype.Component;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;

@Component
public class GeneradorPdfHtml implements GeneradorPdf {
    private final TemplateEngine templateEngine;

    public GeneradorPdfHtml(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    @Override
    public byte[] generar(String plantilla, Object modelo) {
        if (plantilla == null || plantilla.isBlank() || modelo == null) {
            throw new IllegalArgumentException("La plantilla y los datos son obligatorios");
        }
        Context context = new Context();
        if (modelo instanceof Map<?, ?> mapa) {
            mapa.forEach((clave, valor) -> context.setVariable(String.valueOf(clave), valor));
        } else {
            context.setVariable("datos", modelo);
        }
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            String html = templateEngine.process(plantilla, context);
            new PdfRendererBuilder().withHtmlContent(html, null).toStream(salida).run();
            return salida.toByteArray();
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("No se pudo generar el PDF", exception);
        }
    }
}
