package com.techsupply.erp.compras.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.notificaciones.ServicioNotificaciones;
import com.techsupply.erp.compras.api.DetalleRequisicionInputDto;
import com.techsupply.erp.compras.api.RequisicionInputDto;
import com.techsupply.erp.compras.datos.RequisicionRepository;
import com.techsupply.erp.compras.dominio.DetalleRequisicion;
import com.techsupply.erp.compras.dominio.EstadoRequisicion;
import com.techsupply.erp.compras.dominio.Requisicion;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProductoDto;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

class RequisicionServiceTest {

    private RequisicionRepository repositorio;
    private GestionMaestraApi gestionMaestra;
    private GeneradorSecuenciasService secuencias;
    private UsuarioActualService usuarioActual;
    private ServicioAuditoria auditoria;
    private ServicioNotificaciones notificaciones;
    private RequisicionService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(RequisicionRepository.class);
        gestionMaestra = mock(GestionMaestraApi.class);
        secuencias = mock(GeneradorSecuenciasService.class);
        usuarioActual = mock(UsuarioActualService.class);
        auditoria = mock(ServicioAuditoria.class);
        notificaciones = mock(ServicioNotificaciones.class);
        servicio = new RequisicionService(repositorio, gestionMaestra, secuencias,
                usuarioActual, auditoria, notificaciones);
        when(usuarioActual.id()).thenReturn(7L);
        when(gestionMaestra.consultarProducto(anyLong()))
                .thenAnswer(invocacion -> producto(invocacion.getArgument(0)));
        when(repositorio.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    @DisplayName("Crear sin cuerpo lanza error")
    void crearSinCuerpoLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(null));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.crear(new RequisicionInputDto(List.of())));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("Crear genera folio, valida el producto, registra auditoría y notifica")
    void crearGeneraFolioValidaYNotifica() {
        when(secuencias.generarFolio("REQUISICION", "REQ")).thenReturn("REQ-000001");

        var resultado = servicio.crear(new RequisicionInputDto(
                List.of(new DetalleRequisicionInputDto(1L, 10))));

        assertEquals("REQ-000001", resultado.numero());
        assertEquals(EstadoRequisicion.PENDIENTE, resultado.estado());
        assertEquals(7L, resultado.creadaPorUsuarioId());
        assertEquals(1, resultado.detalles().size());
        assertEquals("SKU-1", resultado.detalles().get(0).sku());
        // Una vez para validar el producto y otra al mapear la respuesta.
        verify(gestionMaestra, times(2)).consultarProducto(1L);
        verify(auditoria).registrar(any(Requisicion.class), eq(null), any(Requisicion.class),
                eq(AccionAuditoria.CREAR));
        verify(notificaciones).notificar(eq("COMPRAS"), contains("REQ-000001"));
    }

    @Test
    @DisplayName("Crear valida cada producto de la requisición")
    void crearValidaCadaProducto() {
        when(secuencias.generarFolio("REQUISICION", "REQ")).thenReturn("REQ-000002");
        when(gestionMaestra.consultarProducto(2L))
                .thenThrow(new EntityNotFoundException("No existe el producto 2"));

        assertThrows(EntityNotFoundException.class, () -> servicio.crear(
                new RequisicionInputDto(List.of(
                        new DetalleRequisicionInputDto(1L, 10),
                        new DetalleRequisicionInputDto(2L, 5)))));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("CA-008.1-1: Aprobar busca la requisición, la aprueba y registra auditoría AUTORIZAR")
    void aprobarApruebaYAudita() {
        Requisicion requisicion = requisicionPendiente("REQ-000003");
        when(repositorio.findById(9L)).thenReturn(Optional.of(requisicion));
        when(usuarioActual.id()).thenReturn(8L);

        var resultado = servicio.aprobar(9L);

        assertEquals(EstadoRequisicion.APROBADA, resultado.estado());
        verify(auditoria).registrar(any(Requisicion.class), eq(null), any(Requisicion.class),
                eq(AccionAuditoria.AUTORIZAR));
    }

    @Test
    @DisplayName("CA-008.1-2: Rechazar con motivo nulo o en blanco lanza error")
    void rechazarSinMotivoLanza() {
        Requisicion requisicion = requisicionPendiente("REQ-000004");
        when(repositorio.findById(9L)).thenReturn(Optional.of(requisicion));

        assertThrows(IllegalStateException.class, () -> servicio.rechazar(9L, null));
        assertThrows(IllegalStateException.class, () -> servicio.rechazar(9L, "   "));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("Rechazar con motivo deja la requisición rechazada y audita AUTORIZAR")
    void rechazarConMotivoRechazaYAudita() {
        Requisicion requisicion = requisicionPendiente("REQ-000005");
        when(repositorio.findById(9L)).thenReturn(Optional.of(requisicion));

        var resultado = servicio.rechazar(9L, "Presupuesto insuficiente");

        assertEquals(EstadoRequisicion.RECHAZADA, resultado.estado());
        assertEquals("Presupuesto insuficiente", resultado.motivoRechazo());
        verify(auditoria).registrar(any(Requisicion.class), eq(null), any(Requisicion.class),
                eq(AccionAuditoria.AUTORIZAR));
    }

    @Test
    @DisplayName("Aprobar o rechazar una requisición inexistente lanza EntityNotFoundException")
    void aprobarRequisicionInexistenteLanza() {
        when(repositorio.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> servicio.aprobar(404L));
        assertThrows(EntityNotFoundException.class, () -> servicio.rechazar(404L, "motivo"));
    }

    @Test
    @DisplayName("Obtener con id nulo o inexistente lanza")
    void obtenerIdNuloOInexistenteLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.obtener(null));
        when(repositorio.findById(404L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> servicio.obtener(404L));
    }

    @Test
    @DisplayName("Obtener devuelve la requisición con sus detalles")
    void obtenerDevuelveRequisicion() {
        Requisicion requisicion = requisicionPendiente("REQ-000006");
        when(repositorio.findById(9L)).thenReturn(Optional.of(requisicion));

        var resultado = servicio.obtener(9L);

        assertEquals("REQ-000006", resultado.numero());
        assertEquals(1, resultado.detalles().size());
        assertNotNull(resultado.fecha());
    }

    @Test
    @DisplayName("Listar con estado inválido lanza IllegalArgumentException")
    void listarEstadoInvalidoLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.listar(FiltroBusqueda.predeterminado(), "ESTADO_FANTASMA"));
    }

    @Test
    @DisplayName("Listar filtra por estado y mapea las requisiciones")
    void listarFiltraPorEstado() {
        Requisicion requisicion = requisicionPendiente("REQ-000007");
        when(repositorio.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(requisicion), PageRequest.of(0, 10), 1));

        var resultado = servicio.listar(FiltroBusqueda.predeterminado(), "PENDIENTE");

        assertEquals(1, resultado.contenido().size());
        assertEquals("REQ-000007", resultado.contenido().get(0).numero());
        verify(repositorio).findAll(any(Specification.class), any(Pageable.class));
    }

    private static Requisicion requisicionPendiente(String numero) {
        Requisicion requisicion = new Requisicion(numero, 7L);
        requisicion.agregarDetalle(new DetalleRequisicion(1L, 10));
        return requisicion;
    }

    private static ProductoDto producto(Long id) {
        return new ProductoDto(id, "SKU-" + id, "Producto " + id, "pieza",
                new BigDecimal("100.00"), new BigDecimal("16.00"), 1L, 5L,
                10, 50, 5, null, true);
    }
}
