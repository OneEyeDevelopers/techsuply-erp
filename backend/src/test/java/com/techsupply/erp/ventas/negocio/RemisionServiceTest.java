package com.techsupply.erp.ventas.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.eventos.RemisionEmitida;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.maestra.dominio.Cliente;
import com.techsupply.erp.maestra.dominio.Empleado;
import com.techsupply.erp.maestra.dominio.Producto;
import com.techsupply.erp.seguridad.dominio.Usuario;
import com.techsupply.erp.ventas.datos.OrdenVentaRepository;
import com.techsupply.erp.ventas.datos.RemisionRepository;
import com.techsupply.erp.ventas.dominio.CanalVenta;
import com.techsupply.erp.ventas.dominio.DetalleOV;
import com.techsupply.erp.ventas.dominio.EstadoOrdenVenta;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import com.techsupply.erp.ventas.dominio.Remision;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class RemisionServiceTest {

    private RemisionRepository remisionRepository;
    private OrdenVentaRepository ordenVentaRepository;
    private InventarioApi inventarioApi;
    private GeneradorSecuenciasService generadorSecuencias;
    private UsuarioActualService usuarioActual;
    private PublicadorEventos publicadorEventos;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private RemisionService servicio;

    @BeforeEach
    void preparar() {
        remisionRepository = mock(RemisionRepository.class);
        ordenVentaRepository = mock(OrdenVentaRepository.class);
        inventarioApi = mock(InventarioApi.class);
        generadorSecuencias = mock(GeneradorSecuenciasService.class);
        usuarioActual = mock(UsuarioActualService.class);
        publicadorEventos = mock(PublicadorEventos.class);
        validador = new ValidadorNegocio();
        auditoria = mock(ServicioAuditoria.class);

        servicio = new RemisionService(remisionRepository, ordenVentaRepository, inventarioApi,
                generadorSecuencias, usuarioActual, publicadorEventos, validador, auditoria);

        when(usuarioActual.id()).thenReturn(77L);
        when(generadorSecuencias.generarFolio("REMISION", "REM")).thenReturn("REM-000001");
        when(ordenVentaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(remisionRepository.save(any())).thenAnswer(inv -> {
            Remision r = inv.getArgument(0);
            asignarId(r, 500L);
            return r;
        });
    }

    @Test
    @DisplayName("CA-021-2: Emite remisión, registra salida en InventarioApi, pasa orden a REMITIDA y publica RemisionEmitida")
    void emiteRemisionYPublicaEvento() {
        OrdenVenta orden = ordenConfirmada(25L, 3L, 10L, 4);
        when(ordenVentaRepository.findById(25L)).thenReturn(Optional.of(orden));

        var resultado = servicio.emitirDesdeOrden(25L);

        assertEquals(500L, resultado.id());
        assertEquals("REM-000001", resultado.numero());
        assertEquals(25L, resultado.ordenVentaId());
        assertEquals(EstadoOrdenVenta.REMITIDA, orden.getEstado());

        verify(inventarioApi).registrarSalidaVenta(10L, 3L, 4, 500L, 77L);
        verify(auditoria).registrar(any(), eq(null), any(), eq(AccionAuditoria.CREAR));

        ArgumentCaptor<RemisionEmitida> captor = ArgumentCaptor.forClass(RemisionEmitida.class);
        verify(publicadorEventos).publicar(captor.capture());
        assertEquals(500L, captor.getValue().remisionId());
        assertEquals(25L, captor.getValue().ordenId());
    }

    @Test
    @DisplayName("Si InventarioApi falla por stock insuficiente, orden permanece CONFIRMADA y no publica evento")
    void stockInsuficienteRevierteFlujoYNoPublicaEvento() {
        OrdenVenta orden = ordenConfirmada(25L, 3L, 10L, 50);
        when(ordenVentaRepository.findById(25L)).thenReturn(Optional.of(orden));
        doThrow(new ExcepcionValidacion("stock", "Stock insuficiente para salida de venta"))
                .when(inventarioApi).registrarSalidaVenta(10L, 3L, 50, 500L, 77L);

        assertThrows(ExcepcionValidacion.class, () -> servicio.emitirDesdeOrden(25L));

        assertEquals(EstadoOrdenVenta.CONFIRMADA, orden.getEstado());
        verify(ordenVentaRepository, never()).save(any());
        verify(publicadorEventos, never()).publicar(any());
        verify(auditoria, never()).registrar(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Rechaza emitir remisión si la orden no está en estado CONFIRMADA o no existe")
    void rechazaOrdenNoConfirmadaOInexistente() {
        when(ordenVentaRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> servicio.emitirDesdeOrden(404L));

        OrdenVenta borrador = ordenBorrador(26L, 3L, 10L, 2);
        when(ordenVentaRepository.findById(26L)).thenReturn(Optional.of(borrador));

        assertThrows(ExcepcionValidacion.class, () -> servicio.emitirDesdeOrden(26L));
        verify(inventarioApi, never()).registrarSalidaVenta(any(), any(), any(Integer.class), any(), any());
    }

    private static OrdenVenta ordenConfirmada(Long ordenId, Long almacenId, Long productoId, int cantidad) {
        OrdenVenta orden = ordenBorrador(ordenId, almacenId, productoId, cantidad);
        orden.confirmar();
        return orden;
    }

    private static OrdenVenta ordenBorrador(Long ordenId, Long almacenId, Long productoId, int cantidad) {
        Empleado vendedor = mock(Empleado.class);
        when(vendedor.getId()).thenReturn(2L);
        Usuario usuario = mock(Usuario.class);
        Almacen almacen = mock(Almacen.class);
        when(almacen.getId()).thenReturn(almacenId);
        Producto producto = mock(Producto.class);
        when(producto.getId()).thenReturn(productoId);

        OrdenVenta orden = new OrdenVenta("OV-000010", new Cliente(1L), vendedor,
                CanalVenta.INTERNO, almacen, usuario, null);
        DetalleOV detalle = new DetalleOV(producto, cantidad,
                new BigDecimal("300.00"), BigDecimal.ZERO, new BigDecimal("16.00"));
        asignarId(detalle, 90L);
        orden.agregarDetalle(detalle);
        asignarId(orden, ordenId);
        return orden;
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
