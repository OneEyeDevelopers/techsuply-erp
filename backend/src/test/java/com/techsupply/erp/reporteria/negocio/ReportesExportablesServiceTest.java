package com.techsupply.erp.reporteria.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.reporteria.datos.ReportesConsultasRepository;
import com.techsupply.erp.reporteria.dominio.ReporteTabular;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ReportesExportablesServiceTest {

    private ReportesConsultasRepository consultas;
    private GeneradorPdf generadorPdf;
    private ReportesExportablesService service;

    @BeforeEach
    void preparar() {
        consultas = mock(ReportesConsultasRepository.class);
        generadorPdf = mock(GeneradorPdf.class);
        Clock clock = Clock.fixed(Instant.parse("2026-12-10T16:30:00Z"), ZoneOffset.UTC);

        service = new ReportesExportablesService(
                consultas,
                new ExportadorCsv(),
                new ExportadorPdf(generadorPdf),
                new ValidadorNegocio(),
                clock);
    }

    @Test
    @DisplayName("CA-040-1: Catálogo completo REP-01 a REP-16 disponible")
    void catalogoCompletoDieciseisReportes() {
        var catalogo = service.listarCatalogo();
        assertEquals(16, catalogo.size());
        assertEquals("REP-01", catalogo.get(0).clave());
        assertEquals("REP-16", catalogo.get(15).clave());
    }

    @Test
    @DisplayName("CA-040-2 / RN-R05 y RN-R06: Exportación CSV incluye fecha, parámetros, usuario y leyenda obligatoria")
    void exportaCsvConMetadatosYLeyenda() {
        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);
        when(consultas.ventasPorCliente(desde, hasta)).thenReturn(List.of(
                List.of("Industrias Norte S.A.", "3", "25000.00", "4000.00", "29000.00", "20000.00", "9000.00")));

        byte[] csvBytes = service.exportar("REP-01", "CSV", desde, hasta, "finanzas@techsupply.com (ID 4)");
        String csv = new String(csvBytes, StandardCharsets.UTF_8);

        assertTrue(csv.contains("REP-01 - Ventas por cliente"));
        assertTrue(csv.contains("10/12/2026 10:30:00"));
        assertTrue(csv.contains("finanzas@techsupply.com (ID 4)"));
        assertTrue(csv.contains("desde=2026-12-01, hasta=2026-12-31"));
        assertTrue(csv.contains("Industrias Norte S.A."));
        assertTrue(csv.contains(ReporteTabular.LEYENDA_OFICIAL));
    }

    @Test
    @DisplayName("CA-040-3: Exportación PDF envía metadatos, filas y leyenda legal a la plantilla reporte-tabular")
    @SuppressWarnings("unchecked")
    void exportaPdfConMetadatosYLeyenda() {
        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);
        when(consultas.rotacionInventario(desde, hasta)).thenReturn(List.of(
                List.of("CMP-000001", "Procesador Core i5", "20", "10", "70000.00", "0.50x")));
        when(generadorPdf.generar(eq("reporte-tabular"), any()))
                .thenReturn("%PDF-1.4".getBytes(StandardCharsets.UTF_8));

        byte[] pdf = service.exportar("REP-03", "PDF", desde, hasta, "almacen@techsupply.com (ID 6)");
        assertNotNull(pdf);

        ArgumentCaptor<Object> modeloCaptor = ArgumentCaptor.forClass(Object.class);
        verify(generadorPdf).generar(eq("reporte-tabular"), modeloCaptor.capture());

        Map<String, Object> modelo = (Map<String, Object>) modeloCaptor.getValue();
        assertEquals("REP-03", modelo.get("clave"));
        assertEquals("almacen@techsupply.com (ID 6)", modelo.get("usuario"));
        assertEquals("desde=2026-12-01, hasta=2026-12-31", modelo.get("parametrosTexto"));
        assertEquals("Documento interno sin validez fiscal", modelo.get("leyenda"));
    }

    @Test
    @DisplayName("CA-040-4: Rechaza claves inexistentes, formatos inválidos y rangos de fecha invertidos")
    void validaEntradasDeReportes() {
        LocalDate d1 = LocalDate.of(2026, 12, 10);
        LocalDate d2 = LocalDate.of(2026, 12, 1);

        assertThrows(NoSuchElementException.class,
                () -> service.generar("REP-99", d2, d1, "admin"));
        assertThrows(ExcepcionValidacion.class,
                () -> service.exportar("REP-01", "XLSX", d2, d1, "admin"));
        assertThrows(ExcepcionValidacion.class,
                () -> service.generar("REP-01", d1, d2, "admin"));
    }
}
