package com.techsupply.erp.compras.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.notificaciones.ServicioNotificaciones;
import com.techsupply.erp.compras.api.DevolucionInputDto;
import com.techsupply.erp.compras.datos.DevolucionProveedorRepository;
import com.techsupply.erp.compras.datos.RecepcionRepository;
import com.techsupply.erp.compras.dominio.DetalleOC;
import com.techsupply.erp.compras.dominio.DetalleRecepcion;
import com.techsupply.erp.compras.dominio.DevolucionProveedor;
import com.techsupply.erp.compras.dominio.EstadoCalidad;
import com.techsupply.erp.compras.dominio.EstadoRecepcion;
import com.techsupply.erp.compras.dominio.Recepcion;
import com.techsupply.erp.comun.eventos.DevolucionRegistrada;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.maestra.api.AlmacenDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProductoDto;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * RN-C08: devoluciones a proveedor contra una recepción confirmada.
 */
class DevolucionServiceTest {

    private DevolucionProveedorRepository devoluciones;
    private RecepcionRepository recepciones;
    private GestionMaestraApi gestionMaestra;
    private InventarioApi inventario;
    private GeneradorSecuenciasService secuencias;
    private UsuarioActualService usuarioActual;
    private ServicioAuditoria auditoria;
    private ServicioNotificaciones notificaciones;
    private PublicadorEventos publicador;
    private DevolucionService servicio;

    private Recepcion recepcion;
    private DetalleRecepcion detalle;
    private DetalleOC detalleOC;

    @BeforeEach
    void preparar() {
        devoluciones = mock(DevolucionProveedorRepository.class);
        recepciones = mock(RecepcionRepository.class);
        gestionMaestra = mock(GestionMaestraApi.class);
        inventario = mock(InventarioApi.class);
        secuencias = mock(GeneradorSecuenciasService.class);
        usuarioActual = mock(UsuarioActualService.class);
        auditoria = mock(ServicioAuditoria.class);
        notificaciones = mock(ServicioNotificaciones.class);
        publicador = mock(PublicadorEventos.class);
        servicio = new DevolucionService(devoluciones, recepciones, gestionMaestra, inventario,
                secuencias, usuarioActual, auditoria, notificaciones, publicador);

        detalleOC = mock(DetalleOC.class);
        when(detalleOC.getProductoId()).thenReturn(13L);
        detalle = mock(DetalleRecepcion.class);
        when(detalle.getId()).thenReturn(5L);
        when(detalle.getCantidad()).thenReturn(4);
        when(detalle.getEstadoCalidad()).thenReturn(EstadoCalidad.ACEPTADA);
        when(detalle.getDetalleOC()).thenReturn(detalleOC);
        when(detalle.getPrecioUnitarioRecibido()).thenReturn(new BigDecimal("1700.00"));
        recepcion = mock(Recepcion.class);
        when(recepcion.getId()).thenReturn(1L);
        when(recepcion.getNumero()).thenReturn("REC-000001");
        when(recepcion.getEstado()).thenReturn(EstadoRecepcion.CONFIRMADA);
        when(recepcion.getAlmacenId()).thenReturn(2L);
        when(recepcion.getDetalles()).thenReturn(List.of(detalle));

        when(recepciones.findById(1L)).thenReturn(Optional.of(recepcion));
        when(secuencias.generarFolio("DEVOLUCION_PROVEEDOR", "DEV")).thenReturn("DEV-000001");
        when(usuarioActual.id()).thenReturn(7L);
        when(gestionMaestra.consultarProducto(13L))
                .thenReturn(producto(13L, "RED-000001", "Router WiFi 6 AX3000 v2"));
        when(gestionMaestra.consultarAlmacen(2L)).thenReturn(almacen(2L));
        when(devoluciones.save(any(DevolucionProveedor.class)))
                .thenAnswer(invocacion -> {
                    DevolucionProveedor guardada = invocacion.getArgument(0);
                    asignarId(guardada, 99L);
                    return guardada;
                });
    }

    @Test
    @DisplayName("CA-011-1: Registra la devolución, aplica la salida de inventario y publica el evento")
    void crearDevolucionCompleta() {
        when(devoluciones.sumarDevuelto(5L)).thenReturn(1);

        var respuesta = servicio.crear(new DevolucionInputDto(1L, 5L, 2, "Producto dañado"));

        assertEquals("DEV-000001", respuesta.numero());
        assertEquals(2, respuesta.cantidad());
        assertEquals(13L, respuesta.productoId());
        assertEquals("Almacén Sur", respuesta.almacen());
        verify(inventario).registrarDevolucionProveedor(eq(13L), eq(2L), eq(2),
                eq(new BigDecimal("1700.00")), eq(99L), eq(7L));
        verify(publicador).publicar(any(DevolucionRegistrada.class));
        verify(notificaciones).notificar(eq("COMPRAS"), any());
        verify(auditoria).registrar(eq("devoluciones_proveedor"), eq(99L), eq(null),
                any(), eq(AccionAuditoria.CREAR));
    }

    @Test
    @DisplayName("No permite devolver sobre una recepción sin confirmar")
    void recepcionSinConfirmarFalla() {
        when(recepcion.getEstado()).thenReturn(EstadoRecepcion.EN_REVISION);

        assertThrows(IllegalStateException.class, () ->
                servicio.crear(new DevolucionInputDto(1L, 5L, 1, "Motivo")));
        verify(inventario, never()).registrarDevolucionProveedor(any(), any(), anyInt(), any(),
                any(), any());
    }

    @Test
    @DisplayName("La cantidad no puede exceder lo recibido pendiente de devolver")
    void cantidadExcedidaFalla() {
        when(devoluciones.sumarDevuelto(5L)).thenReturn(3);

        assertThrows(IllegalStateException.class, () ->
                servicio.crear(new DevolucionInputDto(1L, 5L, 2, "Motivo")));
    }

    @Test
    @DisplayName("La línea debe pertenecer a la recepción")
    void lineaAjenaFalla() {
        when(recepcion.getDetalles()).thenReturn(List.of());

        assertThrows(jakarta.persistence.EntityNotFoundException.class, () ->
                servicio.crear(new DevolucionInputDto(1L, 5L, 1, "Motivo")));
    }

    @Test
    @DisplayName("No permite devolver una línea con calidad rechazada")
    void lineaRechazadaFalla() {
        when(detalle.getEstadoCalidad()).thenReturn(EstadoCalidad.RECHAZADA);

        assertThrows(IllegalStateException.class, () ->
                servicio.crear(new DevolucionInputDto(1L, 5L, 1, "Motivo")));
    }

    @Test
    @DisplayName("Lista las devoluciones de una recepción")
    void listarPorRecepcionDevuelveFilas() {
        DevolucionProveedor devolucion = new DevolucionProveedor(
                "DEV-000001", detalle, 1, "Dañado", 7L);
        asignarId(devolucion, 99L);
        when(devoluciones.findAllByDetalleRecepcion_Recepcion_IdOrderByFechaDesc(1L))
                .thenReturn(List.of(devolucion));

        var filas = servicio.listarPorRecepcion(1L);

        assertEquals(1, filas.size());
        assertEquals("DEV-000001", filas.get(0).numero());
        assertEquals("REC-000001", filas.get(0).recepcionNumero());
        assertEquals("RED-000001", filas.get(0).sku());
    }

    @Test
    @DisplayName("Lista paginada de devoluciones con catálogos en lote")
    void listarDevuelvePagina() {
        DevolucionProveedor devolucion = new DevolucionProveedor(
                "DEV-000001", detalle, 1, "Dañado", 7L);
        asignarId(devolucion, 99L);
        when(detalle.getRecepcion()).thenReturn(recepcion);
        when(devoluciones.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(devolucion), PageRequest.of(0, 10), 1));
        when(recepciones.findAllById(List.of(1L))).thenReturn(List.of(recepcion));
        when(gestionMaestra.consultarProductos(List.of(13L)))
                .thenReturn(List.of(producto(13L, "RED-000001", "Router WiFi 6 AX3000 v2")));

        var pagina = servicio.listar(new FiltroBusqueda(0, 10, "fecha",
                Sort.Direction.DESC, new LinkedHashMap<>()));

        assertEquals(1, pagina.totalElementos());
        assertEquals("DEV-000001", pagina.contenido().get(0).numero());
        assertEquals("Almacén Sur", pagina.contenido().get(0).almacen());
    }

    @Test
    @DisplayName("Devolver contra una recepción inexistente lanza")
    void recepcionInexistenteFalla() {
        when(recepciones.findById(99L)).thenReturn(Optional.empty());

        assertThrows(jakarta.persistence.EntityNotFoundException.class, () ->
                servicio.crear(new DevolucionInputDto(99L, 5L, 1, "Motivo")));
    }

    @Test
    @DisplayName("El motivo en blanco se rechaza")
    void motivoEnBlancoFalla() {
        assertThrows(IllegalArgumentException.class, () ->
                servicio.crear(new DevolucionInputDto(1L, 5L, 1, "   ")));
    }

    private static ProductoDto producto(Long id, String sku, String descripcion) {
        return new ProductoDto(id, sku, descripcion, "pieza", new BigDecimal("100.00"),
                new BigDecimal("16.00"), 1L, 1L, 5, 20, 5, null, true);
    }

    private static AlmacenDto almacen(Long id) {
        return new AlmacenDto(id, "ALM-" + id, "Almacén Sur", "Sur", 1000, true);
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
