package com.techsupply.erp.contabilidad.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.contabilidad.api.CuentaContableInputDto;
import com.techsupply.erp.contabilidad.datos.AsientoRepository;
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
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConsultaContableServiceTest {

    private AsientoRepository asientoRepository;
    private CuentaContableRepository cuentaRepository;
    private PartidaAsientoRepository partidaRepository;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private CuentaContableService cuentaService;
    private ConsultaContableService consultaService;

    @BeforeEach
    void preparar() {
        asientoRepository = mock(AsientoRepository.class);
        cuentaRepository = mock(CuentaContableRepository.class);
        partidaRepository = mock(PartidaAsientoRepository.class);
        validador = new ValidadorNegocio();
        auditoria = mock(ServicioAuditoria.class);

        AsientoService asientoService = new AsientoService(
                asientoRepository, cuentaRepository, mock(), mock(), mock(), mock(), validador, auditoria);

        cuentaService = new CuentaContableService(cuentaRepository, validador, auditoria);
        consultaService = new ConsultaContableService(
                asientoRepository, cuentaRepository, partidaRepository, asientoService, validador);
    }

    @Test
    @DisplayName("RF-028 / CA-028-1: Alta y baja lógica de cuenta contable con auditoría")
    void altaYBajaDeCuentaContable() {
        when(cuentaRepository.findByCodigo("1105")).thenReturn(Optional.empty());
        when(cuentaRepository.save(any())).thenAnswer(inv -> {
            CuentaContable c = inv.getArgument(0);
            if (c.getId() == null) {
                asignarId(c, 50L);
            }
            return c;
        });

        var creada = cuentaService.crear(new CuentaContableInputDto(
                "1105", "Inversiones temporales", TipoCuenta.ACTIVO, Naturaleza.DEUDORA, 1, true, null));
        assertEquals(50L, creada.id());
        assertEquals("1105", creada.codigo());
        assertTrue(creada.activa());

        CuentaContable entidad = cuenta(50L, "1105", "Inversiones temporales", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        when(cuentaRepository.findById(50L)).thenReturn(Optional.of(entidad));

        var desactivada = cuentaService.desactivar(50L);
        assertFalse(desactivada.activa());
        verify(auditoria).registrar(eq(entidad), any(), eq(desactivada), eq(AccionAuditoria.BAJA_LOGICA));

        when(cuentaRepository.findByCodigo("1105")).thenReturn(Optional.of(entidad));
        assertThrows(ExcepcionValidacion.class, () -> cuentaService.crear(new CuentaContableInputDto(
                "1105", "Duplicada", TipoCuenta.ACTIVO, Naturaleza.DEUDORA, 1, true, null)));
    }

    @Test
    @DisplayName("RF-030 / RF-034 / CA-030-1 / CA-034-1 / CA-034-2: Mayor general calcula saldo inicial, saldo corrido y trazabilidad con documento")
    void mayorGeneralYTrazabilidadDocumento() {
        CuentaContable bancos = cuenta(1L, "1101", "Bancos y caja", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        CuentaContable clientes = cuenta(2L, "1102", "Clientes", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        PeriodoContable dic = new PeriodoContable(2026, 12);
        asignarId(dic, 12L);
        Usuario usuario = mock(Usuario.class);
        when(usuario.getId()).thenReturn(1L);

        PartidaAsiento p1 = new PartidaAsiento(1, bancos, new BigDecimal("1160.00"), BigDecimal.ZERO);
        PartidaAsiento p2 = new PartidaAsiento(2, clientes, BigDecimal.ZERO, new BigDecimal("1160.00"));
        Asiento asiento = new Asiento(
                "AST-000010", LocalDate.of(2026, 12, 9), "Cobro FAC-000012",
                OrigenAsiento.PAGO_CLIENTE, 8L, "FAC-000012", dic, usuario, List.of(p1, p2));
        asignarId(asiento, 10L);

        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(bancos));
        when(partidaRepository.sumarAntesDeFecha(1L, LocalDate.of(2026, 12, 1)))
                .thenReturn(List.<Object[]>of(new Object[] {new BigDecimal("5000.00"), new BigDecimal("1000.00")}));
        when(partidaRepository.listarMovimientosMayor(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)))
                .thenReturn(List.of(p1));
        when(asientoRepository.findByOrigenTipoAndOrigenIdOrderByFechaAscIdAsc(OrigenAsiento.PAGO_CLIENTE, 8L))
                .thenReturn(List.of(asiento));

        var mayor = consultaService.consultarMayorGeneral(
                1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        assertEquals(new BigDecimal("4000.00"), mayor.saldoInicial());
        assertEquals(new BigDecimal("1160.00"), mayor.totalDebe());
        assertEquals(new BigDecimal("5160.00"), mayor.saldoFinal());
        assertEquals(1, mayor.movimientos().size());
        assertEquals("FAC-000012", mayor.movimientos().get(0).origenNumero());

        var trazabilidad = consultaService.rastrearPorDocumento("PAGO_CLIENTE", 8L);
        assertEquals(1, trazabilidad.size());
        assertEquals("AST-000010", trazabilidad.get(0).numero());
        assertEquals("PAGO_CLIENTE", trazabilidad.get(0).origenTipo());
        assertEquals(8L, trazabilidad.get(0).origenId());
        assertEquals("FAC-000012", trazabilidad.get(0).origenNumero());
    }

    @Test
    @DisplayName("RF-031 / CA-031-1 / CA-031-2: Balance de prueba cuadra sumas iguales en menos de 2 segundos")
    void balanceDePruebaCuadradoEnMenosDeDosSegundos() {
        CuentaContable bancos = cuenta(1L, "1101", "Bancos y caja", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        CuentaContable ventas = cuenta(8L, "4101", "Ventas", TipoCuenta.INGRESOS, Naturaleza.ACREEDORA);

        when(cuentaRepository.findAllByOrderByCodigoAsc()).thenReturn(List.of(bancos, ventas));
        when(partidaRepository.resumirSaldosPorCuenta(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)))
                .thenReturn(List.of(
                        new Object[] {1L, new BigDecimal("2000.00"), BigDecimal.ZERO, new BigDecimal("1000.00"), BigDecimal.ZERO},
                        new Object[] {8L, BigDecimal.ZERO, new BigDecimal("2000.00"), BigDecimal.ZERO, new BigDecimal("1000.00")}));

        Instant inicio = Instant.now();
        var balance = consultaService.consultarBalancePrueba(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        long milis = Duration.between(inicio, Instant.now()).toMillis();

        assertTrue(milis < 2000, "El balance de prueba debe ejecutarse en menos de 2 segundos");
        assertTrue(balance.cuadrado());
        assertEquals(new BigDecimal("2000.00"), balance.totalInicialDeudor());
        assertEquals(new BigDecimal("2000.00"), balance.totalInicialAcreedor());
        assertEquals(new BigDecimal("1000.00"), balance.totalMovimientosDebe());
        assertEquals(new BigDecimal("1000.00"), balance.totalMovimientosHaber());
        assertEquals(new BigDecimal("3000.00"), balance.totalFinalDeudor());
        assertEquals(new BigDecimal("3000.00"), balance.totalFinalAcreedor());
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
