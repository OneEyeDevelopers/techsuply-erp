package com.techsupply.erp.contabilidad.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.techsupply.erp.contabilidad.dominio.PeriodoContable;
import com.techsupply.erp.contabilidad.dominio.TipoCuenta;
import com.techsupply.erp.seguridad.dominio.Usuario;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AsientoServiceTest {

    private AsientoRepository asientoRepository;
    private CuentaContableRepository cuentaRepository;
    private PeriodoContableRepository periodoRepository;
    private PresupuestoRepository presupuestoRepository;
    private ReferenciasContabilidad referencias;
    private GeneradorSecuenciasService generadorSecuencias;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private AsientoService servicio;

    @BeforeEach
    void preparar() {
        asientoRepository = mock(AsientoRepository.class);
        cuentaRepository = mock(CuentaContableRepository.class);
        periodoRepository = mock(PeriodoContableRepository.class);
        presupuestoRepository = mock(PresupuestoRepository.class);
        referencias = mock(ReferenciasContabilidad.class);
        generadorSecuencias = mock(GeneradorSecuenciasService.class);
        validador = new ValidadorNegocio();
        auditoria = mock(ServicioAuditoria.class);

        servicio = new AsientoService(asientoRepository, cuentaRepository, periodoRepository,
                presupuestoRepository, referencias, generadorSecuencias, validador, auditoria);

        when(asientoRepository.save(any())).thenAnswer(inv -> {
            Asiento a = inv.getArgument(0);
            asignarId(a, 100L);
            return a;
        });
        when(generadorSecuencias.generarFolio("ASIENTO_CONTABLE", "AST")).thenReturn("AST-000001");
        Usuario usuarioMock = mock(Usuario.class);
        when(usuarioMock.getId()).thenReturn(1L);
        when(referencias.usuario(1L)).thenReturn(usuarioMock);
    }

    @Test
    @DisplayName("Registra asiento balanceado en periodo abierto usando fecha de zona America/Mexico_City y folio AST-")
    void registraAsientoEnZonaMexicoConFolioConsecutivo() {
        // 2026-12-01T02:30:00Z corresponde al 2026-11-30 20:30 en America/Mexico_City (UTC-6)
        Instant instanteCruceUtc = Instant.parse("2026-12-01T02:30:00Z");
        PeriodoContable noviembre = new PeriodoContable(2026, 11);
        asignarId(noviembre, 11L);

        CuentaContable clientes = cuenta(2L, "1102", "Clientes", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        CuentaContable ventas = cuenta(8L, "4101", "Ventas", TipoCuenta.INGRESOS, Naturaleza.ACREEDORA);

        when(asientoRepository.findFirstByOrigenTipoAndOrigenId(OrigenAsiento.FACTURA, 55L))
                .thenReturn(Optional.empty());
        when(periodoRepository.findByAnioAndMes(2026, 11)).thenReturn(Optional.of(noviembre));
        when(cuentaRepository.findByCodigo("1102")).thenReturn(Optional.of(clientes));
        when(cuentaRepository.findByCodigo("4101")).thenReturn(Optional.of(ventas));

        var resultado = servicio.registrarAsiento(
                "FACTURA", 55L, "FAC-000055", instanteCruceUtc,
                "Factura de venta FAC-000055", 1L,
                List.of(
                        PartidaInputDto.cargo("1102", new BigDecimal("1160.00")),
                        PartidaInputDto.abono("4101", new BigDecimal("1160.00"))));

        assertEquals("AST-000001", resultado.numero());
        assertEquals(LocalDate.of(2026, 11, 30), resultado.fecha());
        assertEquals("2026-11", resultado.periodoEtiqueta());
        assertEquals(2, resultado.partidas().size());
        verify(auditoria).registrar(any(), eq(null), any(), eq(AccionAuditoria.CREAR));
    }

    @Test
    @DisplayName("CA-029.2-1: Rechaza asiento cuando el periodo contable está CERRADO")
    void rechazaAsientoEnPeriodoCerrado() {
        PeriodoContable cerrado = new PeriodoContable(2026, 11);
        cerrado.cerrar(mock(Usuario.class));

        when(periodoRepository.findByAnioAndMes(2026, 11)).thenReturn(Optional.of(cerrado));

        assertThrows(ExcepcionValidacion.class, () -> servicio.registrarAsiento(
                "MANUAL", null, null, Instant.parse("2026-11-15T18:00:00Z"),
                "Intento en periodo cerrado", 1L,
                List.of(
                        PartidaInputDto.cargo("1101", new BigDecimal("500.00")),
                        PartidaInputDto.abono("3101", new BigDecimal("500.00")))));

        verify(asientoRepository, never()).save(any());
        verify(generadorSecuencias, never()).generarFolio(any(), any());
    }

    @Test
    @DisplayName("CA-029-6: Rechaza asiento desbalanceado donde debe != haber")
    void rechazaAsientoDesbalanceado() {
        PeriodoContable abierto = new PeriodoContable(2026, 12);
        CuentaContable bancos = cuenta(1L, "1101", "Bancos y caja", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);
        CuentaContable clientes = cuenta(2L, "1102", "Clientes", TipoCuenta.ACTIVO, Naturaleza.DEUDORA);

        when(periodoRepository.findByAnioAndMes(2026, 12)).thenReturn(Optional.of(abierto));
        when(cuentaRepository.findByCodigo("1101")).thenReturn(Optional.of(bancos));
        when(cuentaRepository.findByCodigo("1102")).thenReturn(Optional.of(clientes));

        assertThrows(ExcepcionValidacion.class, () -> servicio.registrarAsiento(
                "MANUAL", null, null, Instant.parse("2026-12-09T18:00:00Z"),
                "Asiento desbalanceado", 1L,
                List.of(
                        PartidaInputDto.cargo("1101", new BigDecimal("1000.00")),
                        PartidaInputDto.abono("1102", new BigDecimal("999.99")))));

        verify(asientoRepository, never()).save(any());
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
