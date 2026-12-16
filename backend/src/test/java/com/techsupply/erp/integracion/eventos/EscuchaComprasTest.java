package com.techsupply.erp.integracion.eventos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.notificaciones.ServicioNotificaciones;
import com.techsupply.erp.compras.datos.RequisicionRepository;
import com.techsupply.erp.compras.dominio.EstadoRequisicion;
import com.techsupply.erp.compras.dominio.Requisicion;
import com.techsupply.erp.comun.eventos.StockBajoDetectado;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProductoDto;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * RF-008 / RN-C02: ante StockBajoDetectado, Compras genera una requisición
 * automática con la cantidad de reorden, sin duplicar requisiciones abiertas.
 */
class EscuchaComprasTest {

    private RequisicionRepository repositorio;
    private GestionMaestraApi gestionMaestra;
    private GeneradorSecuenciasService secuencias;
    private UsuarioActualService usuarioActual;
    private ServicioNotificaciones notificaciones;
    private EscuchaCompras escucha;

    @BeforeEach
    void preparar() {
        repositorio = mock(RequisicionRepository.class);
        gestionMaestra = mock(GestionMaestraApi.class);
        secuencias = mock(GeneradorSecuenciasService.class);
        usuarioActual = mock(UsuarioActualService.class);
        notificaciones = mock(ServicioNotificaciones.class);
        escucha = new EscuchaCompras(repositorio, gestionMaestra, secuencias,
                usuarioActual, notificaciones);
        when(repositorio.save(any(Requisicion.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    @DisplayName("CA-008-1 / CA-008-3: Genera requisición PENDIENTE con la cantidad de reorden y notifica")
    void generaRequisicionConCantidadDeReorden() {
        StockBajoDetectado evento = evento(13L);
        when(repositorio.findFirstByDetalles_ProductoIdAndEstadoIn(13L,
                List.of(EstadoRequisicion.PENDIENTE, EstadoRequisicion.APROBADA)))
                .thenReturn(Optional.empty());
        when(gestionMaestra.consultarProducto(13L)).thenReturn(producto(13L, 5, 20));
        when(secuencias.generarFolio("REQUISICION", "REQ")).thenReturn("REQ-000099");
        when(usuarioActual.id()).thenReturn(7L);

        escucha.crearRequisicion(evento);

        ArgumentCaptor<Requisicion> captor = ArgumentCaptor.forClass(Requisicion.class);
        verify(repositorio).save(captor.capture());
        Requisicion generada = captor.getValue();
        assertEquals("REQ-000099", generada.getNumero());
        assertEquals(EstadoRequisicion.PENDIENTE, generada.getEstado());
        assertEquals(7L, generada.getCreadaPorUsuarioId());
        assertEquals(1, generada.getDetalles().size());
        assertEquals(13L, generada.getDetalles().get(0).getProductoId());
        assertEquals(20, generada.getDetalles().get(0).getCantidad());
        verify(notificaciones).notificar(eq("COMPRAS"), contains("REQ-000099"));
    }

    @Test
    @DisplayName("CA-008-2: No duplica si ya existe una requisición abierta para el producto (RN-C02)")
    void noDuplicaRequisicionAbierta() {
        when(repositorio.findFirstByDetalles_ProductoIdAndEstadoIn(13L,
                List.of(EstadoRequisicion.PENDIENTE, EstadoRequisicion.APROBADA)))
                .thenReturn(Optional.of(new Requisicion(99L)));

        escucha.crearRequisicion(evento(13L));

        verify(repositorio, never()).save(any());
        verify(notificaciones, never()).notificar(any(), any());
        verify(gestionMaestra, never()).consultarProducto(anyLong());
    }

    @Test
    @DisplayName("No genera cuando el producto no tiene cantidad de reorden (CA-001.2-2)")
    void sinCantidadDeReordenNoGenera() {
        when(repositorio.findFirstByDetalles_ProductoIdAndEstadoIn(13L,
                List.of(EstadoRequisicion.PENDIENTE, EstadoRequisicion.APROBADA)))
                .thenReturn(Optional.empty());
        when(gestionMaestra.consultarProducto(13L)).thenReturn(producto(13L, 5, null));

        escucha.crearRequisicion(evento(13L));

        verify(repositorio, never()).save(any());
        verify(notificaciones, never()).notificar(any(), any());
    }

    @Test
    @DisplayName("Un evento nulo se rechaza")
    void eventoNuloSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> escucha.crearRequisicion(null));
    }

    @Test
    @DisplayName("Sin sesión de usuario, la requisición queda a nombre del usuario 1")
    void usaUsuarioRespaldoSinSesion() {
        when(repositorio.findFirstByDetalles_ProductoIdAndEstadoIn(13L,
                List.of(EstadoRequisicion.PENDIENTE, EstadoRequisicion.APROBADA)))
                .thenReturn(Optional.empty());
        when(gestionMaestra.consultarProducto(13L)).thenReturn(producto(13L, 5, 20));
        when(secuencias.generarFolio("REQUISICION", "REQ")).thenReturn("REQ-000100");
        when(usuarioActual.id()).thenThrow(new IllegalStateException("sin sesión"));

        escucha.crearRequisicion(evento(13L));

        ArgumentCaptor<Requisicion> captor = ArgumentCaptor.forClass(Requisicion.class);
        verify(repositorio).save(captor.capture());
        assertEquals(1L, captor.getValue().getCreadaPorUsuarioId());
    }

    private static StockBajoDetectado evento(Long productoId) {
        return new StockBajoDetectado(productoId, new BigDecimal("4"), new BigDecimal("5"));
    }

    private static ProductoDto producto(Long id, Integer umbral, Integer cantidadReorden) {
        return new ProductoDto(id, "SKU-" + id, "Producto " + id, "pieza",
                new BigDecimal("100.00"), new BigDecimal("16.00"), 1L, 1L,
                umbral, cantidadReorden, 5, null, true);
    }
}
