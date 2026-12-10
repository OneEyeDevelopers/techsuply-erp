package com.techsupply.erp.contabilidad.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.contabilidad.datos.CuentaContableRepository;
import com.techsupply.erp.contabilidad.datos.PartidaAsientoRepository;
import com.techsupply.erp.contabilidad.dominio.Asiento;
import com.techsupply.erp.contabilidad.dominio.CuentaContable;
import com.techsupply.erp.contabilidad.dominio.Naturaleza;
import com.techsupply.erp.contabilidad.dominio.OrigenAsiento;
import com.techsupply.erp.contabilidad.dominio.PartidaAsiento;
import com.techsupply.erp.contabilidad.dominio.PeriodoContable;
import com.techsupply.erp.contabilidad.dominio.TipoCuenta;
import com.techsupply.erp.seguridad.dominio.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EstadosFinancierosServiceTest {

    private CuentaContableRepository cuentaRepository;
    private PartidaAsientoRepository partidaRepository;
    private EstadosFinancierosService service;

    @BeforeEach
    void preparar() {
        cuentaRepository = mock(CuentaContableRepository.class);
        partidaRepository = mock(PartidaAsientoRepository.class);
        service = new EstadosFinancierosService(cuentaRepository, partidaRepository, new ValidadorNegocio());
    }

    @Test
    @DisplayName("CA-032-1 / RN-F08: Estado de Resultados calcula utilidad bruta y utilidad neta")
    void generaEstadoDeResultados() {
        CuentaContable ventas = cuenta(8L, "4101", "Ventas", TipoCuenta.INGRESOS, Naturaleza.ACREEDORA);
        CuentaContable costo = cuenta(9L, "5101", "Costo de ventas", TipoCuenta.COSTOS, Naturaleza.DEUDORA);
        CuentaContable gastos = cuenta(10L, "6102", "Gastos operativos", TipoCuenta.GASTOS, Naturaleza.DEUDORA);

        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);

        when(cuentaRepository.findAllByOrderByCodigoAsc()).thenReturn(List.of(ventas, costo, gastos));
        when(partidaRepository.resumirSaldosPorCuenta(desde, hasta)).thenReturn(List.of(
                new Object[] {8L, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("50000.00")},
                new Object[] {9L, BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("30000.00"), BigDecimal.ZERO},
                new Object[] {10L, BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("8000.00"), BigDecimal.ZERO}));

        var er = service.generarEstadoResultados(desde, hasta);

        assertEquals(new BigDecimal("50000.00"), er.totalIngresos());
        assertEquals(new BigDecimal("30000.00"), er.totalCostos());
        assertEquals(new BigDecimal("20000.00"), er.utilidadBruta());
        assertEquals(new BigDecimal("8000.00"), er.totalGastos());
        assertEquals(new BigDecimal("12000.00"), er.utilidadNeta());
    }

    @Test
    @DisplayName("CA-032-2 / RN-F09: Balance General cuadra Activo = Pasivo + Capital + Resultado del ejercicio")
    void generaBalanceGeneralCuadrado() {
        CuentaContable bancos = cuenta(1L, "1101", "Bancos y caja", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        CuentaContable proveedores = cuenta(5L, "2101", "Proveedores", TipoCuenta.PASIVO, Naturaleza.ACREEDORA);
        CuentaContable capital = cuenta(7L, "3101", "Capital Social", TipoCuenta.CAPITAL, Naturaleza.ACREEDORA);
        CuentaContable ventas = cuenta(8L, "4101", "Ventas", TipoCuenta.INGRESOS, Naturaleza.ACREEDORA);
        CuentaContable costo = cuenta(9L, "5101", "Costo de ventas", TipoCuenta.COSTOS, Naturaleza.DEUDORA);

        LocalDate corte = LocalDate.of(2026, 12, 31);
        when(cuentaRepository.findAllByOrderByCodigoAsc())
                .thenReturn(List.of(bancos, proveedores, capital, ventas, costo));
        when(partidaRepository.resumirSaldosPorCuenta(corte, corte)).thenReturn(List.of(
                new Object[] {1L, new BigDecimal("60000.00"), BigDecimal.ZERO, new BigDecimal("12000.00"), BigDecimal.ZERO},
                new Object[] {5L, BigDecimal.ZERO, new BigDecimal("10000.00"), BigDecimal.ZERO, BigDecimal.ZERO},
                new Object[] {7L, BigDecimal.ZERO, new BigDecimal("50000.00"), BigDecimal.ZERO, BigDecimal.ZERO},
                new Object[] {8L, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("20000.00")},
                new Object[] {9L, BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("8000.00"), BigDecimal.ZERO}));

        var bg = service.generarBalanceGeneral(corte);

        assertTrue(bg.cuadrado());
        assertEquals(new BigDecimal("72000.00"), bg.totalActivos());
        assertEquals(new BigDecimal("10000.00"), bg.totalPasivos());
        assertEquals(new BigDecimal("12000.00"), bg.resultadoEjercicio());
        assertEquals(new BigDecimal("62000.00"), bg.totalCapital());
        assertEquals(new BigDecimal("72000.00"), bg.totalPasivoMasCapital());
    }

    @Test
    @DisplayName("CA-032-3: Flujo de Caja por método directo clasifica cobros y pagos operativos")
    void generaFlujoDeCajaDirecto() {
        CuentaContable bancos = cuenta(1L, "1101", "Bancos y caja", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        CuentaContable clientes = cuenta(2L, "1102", "Clientes", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        CuentaContable proveedores = cuenta(5L, "2101", "Proveedores", TipoCuenta.PASIVO, Naturaleza.ACREEDORA);

        PeriodoContable dic = new PeriodoContable(2026, 12);
        asignarId(dic, 12L);
        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(1L);

        PartidaAsiento cobroEfectivo = new PartidaAsiento(1, bancos, new BigDecimal("15000.00"), BigDecimal.ZERO);
        PartidaAsiento cobroCliente = new PartidaAsiento(2, clientes, BigDecimal.ZERO, new BigDecimal("15000.00"));
        new Asiento("AST-000020", LocalDate.of(2026, 12, 10), "Cobro cliente",
                OrigenAsiento.PAGO_CLIENTE, 3L, "FAC-000003", dic, usuario,
                List.of(cobroEfectivo, cobroCliente));

        PartidaAsiento pagoProv = new PartidaAsiento(1, proveedores, new BigDecimal("6000.00"), BigDecimal.ZERO);
        PartidaAsiento salidaEfectivo = new PartidaAsiento(2, bancos, BigDecimal.ZERO, new BigDecimal("6000.00"));
        new Asiento("AST-000021", LocalDate.of(2026, 12, 15), "Pago proveedor",
                OrigenAsiento.PAGO_PROVEEDOR, 4L, "OC-000004", dic, usuario,
                List.of(pagoProv, salidaEfectivo));

        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);

        when(partidaRepository.sumarAntesDeFechaPorCodigo("1101", desde))
                .thenReturn(List.<Object[]>of(new Object[] {new BigDecimal("25000.00"), new BigDecimal("5000.00")}));
        when(partidaRepository.listarMovimientosPorCodigoCuenta("1101", desde, hasta))
                .thenReturn(List.of(cobroEfectivo, salidaEfectivo));

        var flujo = service.generarFlujoCajaDirecto(desde, hasta);

        assertEquals(new BigDecimal("20000.00"), flujo.saldoInicialEfectivo());
        assertEquals(new BigDecimal("15000.00"), flujo.totalEntradas());
        assertEquals(new BigDecimal("6000.00"), flujo.totalSalidas());
        assertEquals(new BigDecimal("9000.00"), flujo.flujoNetoPeriodo());
        assertEquals(new BigDecimal("29000.00"), flujo.saldoFinalEfectivo());
        assertEquals(2, flujo.conceptos().size());
    }

    private static CuentaContable cuenta(Long id, String codigo, String nombre,
            TipoCuenta tipo, Naturaleza naturaleza) {
        CuentaContable c = new CuentaContable(codigo, nombre, tipo, naturaleza, 1, true, null);
        asignarId(c, id);
        return c;
    }

    private static void asignarId(Object entidad, Long id) {
        try {
            var campo = entidad.getClass().getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidad, id);
        } catch (ReflectiveOperationException excepcion) {
            throw new IllegalStateException(excepcion);
        }
    }
}
