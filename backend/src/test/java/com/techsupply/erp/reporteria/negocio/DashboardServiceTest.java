package com.techsupply.erp.reporteria.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.reporteria.api.KpiDashboardDto;
import com.techsupply.erp.reporteria.datos.DashboardConsultasRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DashboardServiceTest {

    private DashboardConsultasRepository consultas;
    private MutableClock clock;
    private DashboardService service;

    @BeforeEach
    void preparar() {
        consultas = mock(DashboardConsultasRepository.class);
        clock = new MutableClock(Instant.parse("2026-12-10T06:00:00Z"));
        service = new DashboardService(
                consultas, new DashboardCache(clock), new ValidadorNegocio(), clock);
    }

    @Test
    @DisplayName("CA-039-1 y CA-039-2 / RN-R02: Ventas netas concilia con suma de bases (sin IVA)")
    void dashboardPorRolYConciliacionConBasesFacturadas() {
        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);

        BigDecimal sumaBasesFacturas = new BigDecimal("128017.24");
        BigDecimal totalConIva = new BigDecimal("148500.00");
        when(consultas.sumarVentasNetasFacturadas(desde, hasta)).thenReturn(sumaBasesFacturas);
        when(consultas.sumarTotalFacturadoConImpuestos(desde, hasta)).thenReturn(totalConIva);
        when(consultas.contarFacturasEmitidas(desde, hasta)).thenReturn(14L);
        when(consultas.sumarCobranza(desde, hasta)).thenReturn(new BigDecimal("92000.00"));
        when(consultas.sumarCarteraPorCobrarTotal()).thenReturn(new BigDecimal("56500.00"));
        when(consultas.contarOrdenesVentaActivas(desde, hasta)).thenReturn(18L);
        when(consultas.contarCotizacionesPendientes(desde, hasta)).thenReturn(5L);

        when(consultas.sumarValorInventario()).thenReturn(new BigDecimal("310000.00"));
        when(consultas.sumarUnidadesDisponibles()).thenReturn(1240L);
        when(consultas.contarAlertasInventarioActivas()).thenReturn(3L);
        when(consultas.contarMovimientosInventario(desde, hasta)).thenReturn(62L);

        var dashVentas = service.consultarPorRol("VENTAS", desde, hasta);
        assertEquals("VENTAS", dashVentas.rol());
        assertFalse(dashVentas.desdeCache());
        Map<String, KpiDashboardDto> kpisVentas = dashVentas.indicadores().stream()
                .collect(Collectors.toMap(KpiDashboardDto::clave, k -> k));
        assertTrue(kpisVentas.containsKey("ventasNetas"));
        assertTrue(kpisVentas.containsKey("totalFacturado"));
        assertEquals(sumaBasesFacturas, kpisVentas.get("ventasNetas").valor());
        assertEquals(totalConIva, kpisVentas.get("totalFacturado").valor());

        when(consultas.contarEmpleadosActivos()).thenReturn(24L);
        when(consultas.sumarNominaNetaPeriodo(desde, hasta)).thenReturn(new BigDecimal("180000.00"));

        var dashRrhh = service.consultarPorRol("RRHH", desde, hasta);
        assertEquals("RRHH", dashRrhh.rol());
        assertEquals(2, dashRrhh.indicadores().size());

        var dashLogistica = service.consultarPorRol("LOGISTICA", desde, hasta);
        assertEquals("LOGISTICA", dashLogistica.rol());
        assertEquals(4, dashLogistica.indicadores().size());

        var dashAlmacen = service.consultarPorRol("ALMACEN", desde, hasta);
        assertEquals("ALMACEN", dashAlmacen.rol());
        Map<String, KpiDashboardDto> kpisAlmacen = dashAlmacen.indicadores().stream()
                .collect(Collectors.toMap(KpiDashboardDto::clave, k -> k));
        assertTrue(kpisAlmacen.containsKey("valorInventario"));
        assertTrue(kpisAlmacen.containsKey("alertasActivas"));
        assertFalse(kpisAlmacen.containsKey("ventasNetas"));
    }

    @Test
    @DisplayName("CA-039-3: Caché de 60 segundos evita recalcular dentro del TTL y responde en < 5 s")
    void cacheDeSesentaSegundosYDesempeno() {
        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);
        when(consultas.sumarVentasNetasFacturadas(desde, hasta)).thenReturn(new BigDecimal("50000.00"));
        when(consultas.sumarTotalFacturadoConImpuestos(desde, hasta)).thenReturn(new BigDecimal("58000.00"));
        when(consultas.sumarCobranza(desde, hasta)).thenReturn(new BigDecimal("40000.00"));
        when(consultas.calcularUtilidadNetaContable(desde, hasta)).thenReturn(new BigDecimal("15000.00"));
        when(consultas.sumarCarteraVencida(hasta)).thenReturn(BigDecimal.ZERO);
        when(consultas.sumarCuentasPorPagarPendientes()).thenReturn(new BigDecimal("8000.00"));
        when(consultas.sumarValorInventario()).thenReturn(new BigDecimal("120000.00"));
        when(consultas.contarOrdenesCompraActivas()).thenReturn(4L);

        Instant t0 = Instant.now();
        var primero = service.consultarPorRol("DIRECCION", desde, hasta);
        long ms = Duration.between(t0, Instant.now()).toMillis();

        assertTrue(ms < 5000);
        assertFalse(primero.desdeCache());

        clock.avanzarSegundos(30);
        var segundo = service.consultarPorRol("DIRECCION", desde, hasta);
        assertTrue(segundo.desdeCache());
        verify(consultas, times(1)).sumarVentasNetasFacturadas(desde, hasta);

        clock.avanzarSegundos(31);
        var tercero = service.consultarPorRol("DIRECCION", desde, hasta);
        assertFalse(tercero.desdeCache());
        verify(consultas, times(2)).sumarVentasNetasFacturadas(desde, hasta);
    }

    private static final class MutableClock extends Clock {
        private Instant actual;

        MutableClock(Instant inicial) {
            this.actual = inicial;
        }

        void avanzarSegundos(long segundos) {
            this.actual = this.actual.plusSeconds(segundos);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return actual;
        }
    }
}
