package com.techsupply.erp.integracion.eventos;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.compras.api.ComprasApi;
import com.techsupply.erp.compras.api.DevolucionContableDto;
import com.techsupply.erp.compras.api.RecepcionContableDto;
import com.techsupply.erp.comun.eventos.AjusteAutorizado;
import com.techsupply.erp.comun.eventos.DevolucionRegistrada;
import com.techsupply.erp.comun.eventos.FacturaEmitida;
import com.techsupply.erp.comun.eventos.PagoRegistrado;
import com.techsupply.erp.comun.eventos.RecepcionConfirmada;
import com.techsupply.erp.comun.eventos.RemisionEmitida;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.contabilidad.api.ContabilidadApi;
import com.techsupply.erp.contabilidad.api.PartidaInputDto;
import com.techsupply.erp.inventario.api.AjusteContableDto;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.inventario.dominio.TipoAjuste;
import com.techsupply.erp.ventas.api.FacturaContableDto;
import com.techsupply.erp.ventas.api.PagoContableDto;
import com.techsupply.erp.ventas.api.RemisionContableDto;
import com.techsupply.erp.ventas.api.VentasApi;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EscuchaContabilidadTest {

    private ContabilidadApi contabilidadApi;
    private ComprasApi comprasApi;
    private InventarioApi inventarioApi;
    private VentasApi ventasApi;
    private UsuarioActualService usuarioActual;
    private EscuchaContabilidad escucha;

    @BeforeEach
    void preparar() {
        contabilidadApi = mock(ContabilidadApi.class);
        comprasApi = mock(ComprasApi.class);
        inventarioApi = mock(InventarioApi.class);
        ventasApi = mock(VentasApi.class);
        usuarioActual = mock(UsuarioActualService.class);
        when(usuarioActual.id()).thenReturn(1L);

        escucha = new EscuchaContabilidad(
                contabilidadApi, comprasApi, inventarioApi, ventasApi, usuarioActual);
    }

    @Test
    @DisplayName("CA-029-1: Recepción confirmada genera asiento 1103 (10,000) + 1104 (1,600) vs 2101 (11,600)")
    void contabilizaRecepcionConfirmada() {
        Instant instante = Instant.parse("2026-12-09T18:00:00Z");
        when(comprasApi.consultarRecepcion(10L)).thenReturn(new RecepcionContableDto(
                10L, "REC-000010", instante, 1L, 1L,
                new BigDecimal("10000.00"), new BigDecimal("1600.00"), new BigDecimal("11600.00")));

        escucha.contabilizarRecepcion(new RecepcionConfirmada(10L, instante));

        verify(contabilidadApi).registrarAsiento(
                eq("RECEPCION"), eq(10L), eq("REC-000010"), eq(instante), any(), eq(1L),
                eq(List.of(
                        PartidaInputDto.cargo("1103", new BigDecimal("10000.00")),
                        PartidaInputDto.cargo("1104", new BigDecimal("1600.00")),
                        PartidaInputDto.abono("2101", new BigDecimal("11600.00")))));
    }

    @Test
    @DisplayName("RF-011: Devolución a proveedor revierte 2101 (1,160) vs 1103 (1,000) + 1104 (160)")
    void contabilizaDevolucionProveedor() {
        Instant instante = Instant.parse("2026-12-09T18:00:00Z");
        when(comprasApi.consultarDevolucion(4L)).thenReturn(new DevolucionContableDto(
                4L, "DEV-000004", 10L, 1L,
                new BigDecimal("1000.00"), new BigDecimal("160.00"), new BigDecimal("1160.00")));

        escucha.contabilizarDevolucion(new DevolucionRegistrada(4L, instante));

        verify(contabilidadApi).registrarAsiento(
                eq("DEVOLUCION_PROVEEDOR"), eq(4L), eq("DEV-000004"), eq(instante), any(), eq(1L),
                eq(List.of(
                        PartidaInputDto.cargo("2101", new BigDecimal("1160.00")),
                        PartidaInputDto.abono("1103", new BigDecimal("1000.00")),
                        PartidaInputDto.abono("1104", new BigDecimal("160.00")))));
    }

    @Test
    @DisplayName("CA-029-3: Remisión emitida registra costo de venta 5101 (700) vs 1103 (700)")
    void contabilizaRemisionCostoVenta() {
        Instant instante = Instant.parse("2026-12-09T18:00:00Z");
        when(ventasApi.consultarRemisionContable(7L)).thenReturn(new RemisionContableDto(
                7L, "REM-000007", instante, 3L, new BigDecimal("700.00")));

        escucha.contabilizarRemision(new RemisionEmitida(7L, 3L, instante));

        verify(contabilidadApi).registrarAsiento(
                eq("REMISION"), eq(7L), eq("REM-000007"), eq(instante), any(), eq(1L),
                eq(List.of(
                        PartidaInputDto.cargo("5101", new BigDecimal("700.00")),
                        PartidaInputDto.abono("1103", new BigDecimal("700.00")))));
    }

    @Test
    @DisplayName("CA-029-2 / CA-029-4: Factura emitida y pago de cliente registran 1102 vs 4101+2102 y 1101 vs 1102")
    void contabilizaFacturaYPagoCliente() {
        Instant instante = Instant.parse("2026-12-09T18:00:00Z");
        when(ventasApi.consultarFacturaContable(12L)).thenReturn(new FacturaContableDto(
                12L, "FAC-000012", LocalDate.of(2026, 12, 9), 7L,
                new BigDecimal("1000.00"), new BigDecimal("160.00"), new BigDecimal("1160.00")));
        when(ventasApi.consultarPagoContable(8L)).thenReturn(new PagoContableDto(
                8L, 12L, "FAC-000012", LocalDate.of(2026, 12, 9), new BigDecimal("1160.00")));

        escucha.contabilizarFactura(new FacturaEmitida(12L, instante));
        escucha.contabilizarPago(new PagoRegistrado(8L, instante));

        verify(contabilidadApi).registrarAsiento(
                eq("FACTURA"), eq(12L), eq("FAC-000012"), eq(instante), any(), eq(1L),
                eq(List.of(
                        PartidaInputDto.cargo("1102", new BigDecimal("1160.00")),
                        PartidaInputDto.abono("4101", new BigDecimal("1000.00")),
                        PartidaInputDto.abono("2102", new BigDecimal("160.00")))));

        verify(contabilidadApi).registrarAsiento(
                eq("PAGO_CLIENTE"), eq(8L), eq("FAC-000012"), eq(instante), any(), eq(1L),
                eq(List.of(
                        PartidaInputDto.cargo("1101", new BigDecimal("1160.00")),
                        PartidaInputDto.abono("1102", new BigDecimal("1160.00")))));
    }

    @Test
    @DisplayName("CA-015-2 / RF-015: Ajustes positivo y negativo de inventario por 5,000 registran 1103 vs 5102")
    void contabilizaAjustesPositivoYNegativo() {
        Instant instante = Instant.parse("2026-12-09T18:00:00Z");
        when(inventarioApi.consultarAjuste(20L)).thenReturn(new AjusteContableDto(
                20L, "AJT-000020", 1L, 1L, TipoAjuste.POSITIVO, 5,
                new BigDecimal("1000.00"), new BigDecimal("5000.00")));
        when(inventarioApi.consultarAjuste(21L)).thenReturn(new AjusteContableDto(
                21L, "AJT-000021", 1L, 1L, TipoAjuste.NEGATIVO, 5,
                new BigDecimal("1000.00"), new BigDecimal("5000.00")));

        escucha.contabilizarAjuste(new AjusteAutorizado(20L, instante));
        escucha.contabilizarAjuste(new AjusteAutorizado(21L, instante));

        verify(contabilidadApi).registrarAsiento(
                eq("AJUSTE_INVENTARIO"), eq(20L), eq("AJT-000020"), eq(instante), any(), eq(1L),
                eq(List.of(
                        PartidaInputDto.cargo("1103", new BigDecimal("5000.00")),
                        PartidaInputDto.abono("5102", new BigDecimal("5000.00")))));

        verify(contabilidadApi).registrarAsiento(
                eq("AJUSTE_INVENTARIO"), eq(21L), eq("AJT-000021"), eq(instante), any(), eq(1L),
                eq(List.of(
                        PartidaInputDto.cargo("5102", new BigDecimal("5000.00")),
                        PartidaInputDto.abono("1103", new BigDecimal("5000.00")))));
    }

    @Test
    @DisplayName("CA-029.3-2: Remisión de 5 piezas con costo promedio 110 contabiliza costo de ventas de 550")
    void contabilizaRemisionConCostoPromedioPonderado() {
        Instant instante = Instant.parse("2026-12-10T12:00:00Z");
        when(ventasApi.consultarRemisionContable(15L)).thenReturn(new RemisionContableDto(
                15L, "REM-000015", instante, 9L, new BigDecimal("550.00")));

        escucha.contabilizarRemision(new RemisionEmitida(15L, 9L, instante));

        verify(contabilidadApi).registrarAsiento(
                eq("REMISION"), eq(15L), eq("REM-000015"), eq(instante), any(), eq(1L),
                eq(List.of(
                        PartidaInputDto.cargo("5101", new BigDecimal("550.00")),
                        PartidaInputDto.abono("1103", new BigDecimal("550.00")))));
    }
}
