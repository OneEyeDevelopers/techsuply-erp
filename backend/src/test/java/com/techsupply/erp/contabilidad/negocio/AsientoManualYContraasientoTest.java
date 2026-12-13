package com.techsupply.erp.contabilidad.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.contabilidad.api.AsientoManualInputDto;
import com.techsupply.erp.contabilidad.api.PartidaInputDto;
import com.techsupply.erp.contabilidad.datos.AsientoRepository;
import com.techsupply.erp.contabilidad.datos.CuentaContableRepository;
import com.techsupply.erp.contabilidad.datos.PeriodoContableRepository;
import com.techsupply.erp.contabilidad.datos.PresupuestoRepository;
import com.techsupply.erp.contabilidad.datos.ReferenciasContabilidad;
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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AsientoManualYContraasientoTest {

    private AsientoRepository asientoRepository;
    private CuentaContableRepository cuentaRepository;
    private PeriodoContableRepository periodoRepository;
    private ReferenciasContabilidad referencias;
    private GeneradorSecuenciasService generadorSecuencias;
    private ServicioAuditoria auditoria;
    private AsientoService service;

    @BeforeEach
    void preparar() {
        asientoRepository = mock(AsientoRepository.class);
        cuentaRepository = mock(CuentaContableRepository.class);
        periodoRepository = mock(PeriodoContableRepository.class);
        referencias = mock(ReferenciasContabilidad.class);
        generadorSecuencias = mock(GeneradorSecuenciasService.class);
        auditoria = mock(ServicioAuditoria.class);

        service = new AsientoService(
                asientoRepository, cuentaRepository, periodoRepository,
                mock(PresupuestoRepository.class), referencias, generadorSecuencias,
                new ValidadorNegocio(), auditoria);

        when(asientoRepository.save(any())).thenAnswer(inv -> {
            Asiento a = inv.getArgument(0);
            if (a.getId() == null) {
                asignarId(a, 100L);
            }
            return a;
        });
    }

    @Test
    @DisplayName("RF-029.1: Registra asiento manual balanceado en periodo abierto y audita")
    void registraAsientoManualBalanceado() {
        PeriodoContable dic = new PeriodoContable(2026, 12);
        asignarId(dic, 12L);
        CuentaContable gastos = cuenta(10L, "6102", "Gastos operativos", TipoCuenta.GASTOS, Naturaleza.DEUDORA);
        CuentaContable bancos = cuenta(1L, "1101", "Bancos y caja", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        Usuario finanzas = mock(Usuario.class);
        when(finanzas.getId()).thenReturn(4L);

        when(periodoRepository.findByAnioAndMes(2026, 12)).thenReturn(Optional.of(dic));
        when(cuentaRepository.findByCodigo("6102")).thenReturn(Optional.of(gastos));
        when(cuentaRepository.findByCodigo("1101")).thenReturn(Optional.of(bancos));
        when(generadorSecuencias.generarFolio("ASIENTO_CONTABLE", "AST")).thenReturn("AST-000050");
        when(referencias.usuario(4L)).thenReturn(finanzas);

        var input = new AsientoManualInputDto(
                LocalDate.of(2026, 12, 9),
                "Pago de servicios de oficina",
                List.of(
                        PartidaInputDto.cargo("6102", new BigDecimal("2500.00")),
                        PartidaInputDto.abono("1101", new BigDecimal("2500.00"))));

        var creado = service.registrarAsientoManual(input, 4L);

        assertEquals("AST-000050", creado.numero());
        assertEquals("MANUAL", creado.origenTipo());
        assertNull(creado.origenId());
        assertEquals(2, creado.partidas().size());
        verify(auditoria).registrar(any(Asiento.class), eq(null), eq(creado), eq(AccionAuditoria.CREAR));
    }

    @Test
    @DisplayName("RF-029.1: Contraasiento invierte cargos y abonos y bloquea duplicados")
    void generaContraasientoYBloqueaDuplicados() {
        PeriodoContable dic = new PeriodoContable(2026, 12);
        asignarId(dic, 12L);
        CuentaContable gastos = cuenta(10L, "6102", "Gastos operativos", TipoCuenta.GASTOS, Naturaleza.DEUDORA);
        CuentaContable bancos = cuenta(1L, "1101", "Bancos y caja", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        Usuario finanzas = mock(Usuario.class);
        when(finanzas.getId()).thenReturn(4L);

        Asiento original = new Asiento(
                "AST-000050", LocalDate.of(2026, 12, 9), "Asiento original",
                OrigenAsiento.MANUAL, null, null, dic, finanzas,
                List.of(
                        new PartidaAsiento(1, gastos, new BigDecimal("2500.00"), BigDecimal.ZERO),
                        new PartidaAsiento(2, bancos, BigDecimal.ZERO, new BigDecimal("2500.00"))));
        asignarId(original, 50L);

        when(asientoRepository.findById(50L)).thenReturn(Optional.of(original));
        when(asientoRepository.existsByContraasientoDe_Id(50L)).thenReturn(false);

        var reversa = service.generarContraasiento(50L, "Error de captura", 4L);

        assertEquals("AST-000050-C", reversa.numero());
        assertEquals("Contraasiento de AST-000050", reversa.descripcion());
        assertEquals(BigDecimal.ZERO, reversa.partidas().get(0).debe());
        assertEquals(new BigDecimal("2500.00"), reversa.partidas().get(0).haber());
        assertEquals(new BigDecimal("2500.00"), reversa.partidas().get(1).debe());
        assertEquals(BigDecimal.ZERO, reversa.partidas().get(1).haber());

        // Segundo intento sobre el mismo asiento debe rechazarse
        when(asientoRepository.existsByContraasientoDe_Id(50L)).thenReturn(true);
        assertThrows(ExcepcionValidacion.class,
                () -> service.generarContraasiento(50L, "Duplicado", 4L));
        verify(asientoRepository).save(any(Asiento.class));
    }

    @Test
    @DisplayName("CA-028-2 / CA-029.1-1: Rechaza asiento sobre cuenta que no es de detalle o sin descripción")
    void rechazaCuentaNoDetalleYAsientoSinDescripcion() {
        PeriodoContable dic = new PeriodoContable(2026, 12);
        asignarId(dic, 12L);
        CuentaContable cuentaPadre = new CuentaContable("1000", "ACTIVO", TipoCuenta.ACTIVO, Naturaleza.DEUDORA, 1, false, null);
        asignarId(cuentaPadre, 20L);
        CuentaContable bancos = cuenta(1L, "1101", "Bancos y caja", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);

        when(periodoRepository.findByAnioAndMes(2026, 12)).thenReturn(Optional.of(dic));
        when(cuentaRepository.findByCodigo("1000")).thenReturn(Optional.of(cuentaPadre));
        when(cuentaRepository.findByCodigo("1101")).thenReturn(Optional.of(bancos));

        var sinDescripcion = new AsientoManualInputDto(
                LocalDate.of(2026, 12, 9), "   ",
                List.of(PartidaInputDto.cargo("1101", new BigDecimal("100.00")),
                        PartidaInputDto.abono("1101", new BigDecimal("100.00"))));
        assertThrows(ExcepcionValidacion.class, () -> service.registrarAsientoManual(sinDescripcion, 4L));

        var sobreCuentaPadre = new AsientoManualInputDto(
                LocalDate.of(2026, 12, 9), "Movimiento inválido en cuenta padre",
                List.of(PartidaInputDto.cargo("1000", new BigDecimal("100.00")),
                        PartidaInputDto.abono("1101", new BigDecimal("100.00"))));
        assertThrows(ExcepcionValidacion.class, () -> service.registrarAsientoManual(sobreCuentaPadre, 4L));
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
