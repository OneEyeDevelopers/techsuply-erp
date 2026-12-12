package com.techsupply.erp.contabilidad.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.eventos.PeriodoCerrado;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.contabilidad.datos.PeriodoContableRepository;
import com.techsupply.erp.contabilidad.datos.ReferenciasContabilidad;
import com.techsupply.erp.contabilidad.dominio.EstadoPeriodo;
import com.techsupply.erp.contabilidad.dominio.PeriodoContable;
import com.techsupply.erp.seguridad.dominio.Usuario;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PeriodoServiceTest {

    private PeriodoContableRepository periodoRepository;
    private ReferenciasContabilidad referencias;
    private UsuarioActualService usuarioActual;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private PublicadorEventos publicadorEventos;
    private PeriodoService service;

    @BeforeEach
    void preparar() {
        periodoRepository = mock(PeriodoContableRepository.class);
        referencias = mock(ReferenciasContabilidad.class);
        usuarioActual = mock(UsuarioActualService.class);
        validador = new ValidadorNegocio();
        auditoria = mock(ServicioAuditoria.class);
        publicadorEventos = mock(PublicadorEventos.class);

        service = new PeriodoService(periodoRepository, referencias, usuarioActual,
                validador, auditoria, publicadorEventos);

        when(periodoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("RF-029.2: Cierra periodo abierto, registra auditoría y publica evento PeriodoCerrado")
    void cierraPeriodoYPublicaEvento() {
        PeriodoContable periodo = new PeriodoContable(2026, 11);
        asignarId(periodo, 11L);
        Usuario finanzas = mock(Usuario.class);
        when(finanzas.getId()).thenReturn(4L);

        when(periodoRepository.findById(11L)).thenReturn(Optional.of(periodo));
        when(usuarioActual.id()).thenReturn(4L);
        when(referencias.usuario(4L)).thenReturn(finanzas);

        var resultado = service.cerrar(11L);

        assertEquals(EstadoPeriodo.CERRADO, resultado.estado());
        assertEquals(4L, resultado.cerradoPorUsuarioId());
        assertNotNull(resultado.fechaCierre());
        verify(auditoria).registrar(eq(periodo), any(), eq(resultado), eq(AccionAuditoria.CIERRE_PERIODO));
        verify(publicadorEventos).publicar(argThat(evento ->
                evento instanceof PeriodoCerrado pc
                        && pc.periodoId().equals(11L)
                        && pc.anio() == 2026
                        && pc.mes() == 11
                        && pc.cerradoPorUsuarioId().equals(4L)));
    }

    @Test
    @DisplayName("CA-029.2-2: Reabre periodo cerrado dejando motivo registrado en auditoría")
    void reabrePeriodoConMotivoAuditado() {
        PeriodoContable periodo = new PeriodoContable(2026, 11);
        asignarId(periodo, 11L);
        Usuario finanzas = mock(Usuario.class);
        when(finanzas.getId()).thenReturn(4L);
        periodo.cerrar(finanzas);

        Usuario direccion = mock(Usuario.class);
        when(direccion.getId()).thenReturn(7L);

        when(periodoRepository.findById(11L)).thenReturn(Optional.of(periodo));
        when(usuarioActual.id()).thenReturn(7L);
        when(referencias.usuario(7L)).thenReturn(direccion);

        var resultado = service.reabrir(11L, "Ajuste fiscal autorizado por Dirección");

        assertEquals(EstadoPeriodo.ABIERTO, resultado.estado());
        assertNull(resultado.cerradoPorUsuarioId());
        assertNull(resultado.fechaCierre());
        verify(auditoria).registrar(
                eq(periodo),
                any(),
                argThat(nuevo -> nuevo instanceof Map<?, ?> mapa
                        && "Ajuste fiscal autorizado por Dirección".equals(mapa.get("motivoReapertura"))
                        && Long.valueOf(7L).equals(mapa.get("reabiertoPorUsuarioId"))),
                eq(AccionAuditoria.REAPERTURA_PERIODO));
    }

    @Test
    @DisplayName("RN-F06: Rechaza reapertura cuando no se proporciona motivo")
    void rechazaReaperturaSinMotivo() {
        PeriodoContable periodo = new PeriodoContable(2026, 11);
        asignarId(periodo, 11L);
        periodo.cerrar(mock(Usuario.class));

        when(periodoRepository.findById(11L)).thenReturn(Optional.of(periodo));

        assertThrows(ExcepcionValidacion.class, () -> service.reabrir(11L, "   "));
        verify(periodoRepository, never()).save(any());
        verify(auditoria, never()).registrar(any(), any(), any(), any());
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
