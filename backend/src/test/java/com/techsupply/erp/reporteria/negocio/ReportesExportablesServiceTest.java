package com.techsupply.erp.reporteria.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;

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
    @DisplayName("RF-040: Catálogo completo REP-01 a REP-16 disponible")
    void catalogoCompletoDieciseisReportes() {
        var catalogo = service.listarCatalogo();
        assertEquals(16, catalogo.size());
        assertEquals("REP-01", catalogo.get(0).clave());
        assertEquals("REP-16", catalogo.get(15).clave());
    }

    @Test
    @DisplayName("CA-040-3 / RN-R01: Filtra catálogo por rol y bloquea reportes no autorizados")
    void permisosPorRolEnCatalogoYExportacion() {
        var catVentas = service.listarCatalogo(Set.of("ROLE_VENTAS"));
        assertTrue(catVentas.stream().anyMatch(r -> r.clave().equals("REP-01")));
        assertFalse(catVentas.stream().anyMatch(r -> r.clave().equals("REP-04")));
        assertFalse(catVentas.stream().anyMatch(r -> r.clave().equals("REP-15")));
        assertFalse(catVentas.stream().anyMatch(r -> r.clave().equals("REP-16")));

        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);

        assertThrows(AccessDeniedException.class,
                () -> service.exportar("REP-04", "PDF", desde, hasta, "ventas", Set.of("VENTAS")));
        assertThrows(AccessDeniedException.class,
                () -> service.generar("REP-15", desde, hasta, "admin", Set.of("ADMIN")));
        assertThrows(AccessDeniedException.class,
                () -> service.exportar("REP-16", "CSV", desde, hasta, "finanzas", Set.of("FINANZAS")));

        var catRrhh = service.listarCatalogo(Set.of("ROLE_RRHH"));
        assertEquals(1, catRrhh.size());
        assertEquals("REP-15", catRrhh.get(0).clave());

        var catLogistica = service.listarCatalogo(Set.of("ROLE_LOGISTICA")).stream()
                .map(c -> c.clave()).toList();
        assertEquals(List.of("REP-03", "REP-12", "REP-13", "REP-14"), catLogistica);
    }

    @Test
    @DisplayName("CA-040-2 / CA-040-4 / RN-R05 / RN-R06: Exportación CSV incluye fecha, parámetros, usuario y leyenda obligatoria")
    void exportaCsvConMetadatosYLeyenda() {
        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);
        when(consultas.ventasPorCliente(desde, hasta)).thenReturn(List.of(
                List.of("Industrias Norte S.A.", "3", "25000.00", "4000.00", "29000.00", "20000.00", "9000.00")));

        byte[] csvBytes = service.exportar(
                "REP-01", "CSV", desde, hasta, "finanzas@techsupply.com (ID 4)", Set.of("FINANZAS"));
        String csv = new String(csvBytes, StandardCharsets.UTF_8);

        assertTrue(csv.contains("REP-01 - Ventas por cliente"));
        assertTrue(csv.contains("10/12/2026 10:30:00"));
        assertTrue(csv.contains("finanzas@techsupply.com (ID 4)"));
        assertTrue(csv.contains("desde=2026-12-01, hasta=2026-12-31"));
        assertTrue(csv.contains("Industrias Norte S.A."));
        assertTrue(csv.contains(ReporteTabular.LEYENDA_OFICIAL));
    }

    @Test
    @DisplayName("CA-040-2: Exportación PDF envía metadatos, filas y leyenda legal a la plantilla reporte-tabular")
    @SuppressWarnings("unchecked")
    void exportaPdfConMetadatosYLeyenda() {
        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);
        when(consultas.rotacionInventario(desde, hasta)).thenReturn(List.of(
                List.of("CMP-000001", "Procesador Core i5", "20", "10", "70000.00", "0.50x")));
        when(generadorPdf.generar(eq("reporte-tabular"), any()))
                .thenReturn("%PDF-1.4".getBytes(StandardCharsets.UTF_8));

        byte[] pdf = service.exportar(
                "REP-03", "PDF", desde, hasta, "almacen@techsupply.com (ID 6)", Set.of("ALMACEN"));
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
    @DisplayName("CA-040-1: Genera reportes REP-02 a REP-16 con roles autorizados y valida entradas")
    void generaReportesRestantesYValidaEntradas() {
        LocalDate d1 = LocalDate.of(2026, 12, 1);
        LocalDate d2 = LocalDate.of(2026, 12, 31);

        assertEquals("REP-02", service.generar("REP-02", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-04", service.generar("REP-04", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-05", service.generar("REP-05", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-06", service.generar("REP-06", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-07", service.generar("REP-07", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-08", service.generar("REP-08", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-09", service.generar("REP-09", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-10", service.generar("REP-10", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-11", service.generar("REP-11", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-12", service.generar("REP-12", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-13", service.generar("REP-13", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-14", service.generar("REP-14", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-15", service.generar("REP-15", d1, d2, "u", Set.of("DIRECCION")).clave());
        assertEquals("REP-16", service.generar("REP-16", d1, d2, "u", Set.of("DIRECCION")).clave());

        assertThrows(NoSuchElementException.class,
                () -> service.generar("REP-99", d1, d2, "admin", Set.of("DIRECCION")));
        assertThrows(ExcepcionValidacion.class,
                () -> service.exportar("REP-01", "XLSX", d1, d2, "admin", Set.of("DIRECCION")));
        assertThrows(ExcepcionValidacion.class,
                () -> service.generar("REP-01", d2, d1, "admin", Set.of("DIRECCION")));
    }
}
