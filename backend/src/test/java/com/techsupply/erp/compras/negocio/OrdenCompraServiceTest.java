package com.techsupply.erp.compras.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.notificaciones.ServicioNotificaciones;
import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import com.techsupply.erp.compras.api.DetalleOCInputDto;
import com.techsupply.erp.compras.api.DevolucionContableDto;
import com.techsupply.erp.compras.api.OrdenCompraInputDto;
import com.techsupply.erp.compras.api.OrdenContableDto;
import com.techsupply.erp.compras.api.RecepcionDetalleInputDto;
import com.techsupply.erp.compras.api.RecepcionInputDto;
import com.techsupply.erp.compras.api.RecepcionContableDto;
import com.techsupply.erp.compras.datos.CuentaPorPagarRepository;
import com.techsupply.erp.compras.datos.DevolucionProveedorRepository;
import com.techsupply.erp.compras.datos.OrdenCompraRepository;
import com.techsupply.erp.compras.datos.RecepcionRepository;
import com.techsupply.erp.compras.datos.RequisicionRepository;
import com.techsupply.erp.compras.dominio.CuentaPorPagar;
import com.techsupply.erp.compras.dominio.DetalleOC;
import com.techsupply.erp.compras.dominio.DevolucionProveedor;
import com.techsupply.erp.compras.dominio.DetalleRecepcion;
import com.techsupply.erp.compras.dominio.DetalleRecepcion;
import com.techsupply.erp.compras.dominio.DetalleRequisicion;
import com.techsupply.erp.compras.dominio.EstadoCalidad;
import com.techsupply.erp.compras.dominio.EstadoOrdenCompra;
import com.techsupply.erp.compras.dominio.EstadoRecepcion;
import com.techsupply.erp.compras.dominio.EstadoRequisicion;
import com.techsupply.erp.compras.dominio.OrdenCompra;
import com.techsupply.erp.compras.dominio.Recepcion;
import com.techsupply.erp.compras.dominio.Requisicion;
import com.techsupply.erp.comun.eventos.OrdenCompraEmitida;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.eventos.RecepcionConfirmada;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.maestra.api.AlmacenDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProductoDto;
import com.techsupply.erp.maestra.api.ProveedorDto;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

class OrdenCompraServiceTest {

    private OrdenCompraRepository ordenCompraRepository;
    private RequisicionRepository requisicionRepository;
    private GestionMaestraApi gestionMaestra;
    private InventarioApi inventario;
    private GeneradorSecuenciasService secuencias;
    private UsuarioActualService usuarioActual;
    private PublicadorEventos eventos;
    private ServicioNotificaciones notificaciones;
    private GeneradorPdf generadorPdf;
    private RecepcionRepository recepcionRepository;
    private DevolucionProveedorRepository devolucionRepository;
    private CuentaPorPagarRepository cuentaPorPagarRepository;
    private OrdenCompraService servicio;

    @BeforeEach
    void preparar() {
        ordenCompraRepository = mock(OrdenCompraRepository.class);
        requisicionRepository = mock(RequisicionRepository.class);
        gestionMaestra = mock(GestionMaestraApi.class);
        inventario = mock(InventarioApi.class);
        secuencias = mock(GeneradorSecuenciasService.class);
        usuarioActual = mock(UsuarioActualService.class);
        eventos = mock(PublicadorEventos.class);
        notificaciones = mock(ServicioNotificaciones.class);
        generadorPdf = mock(GeneradorPdf.class);
        recepcionRepository = mock(RecepcionRepository.class);
        cuentaPorPagarRepository = mock(CuentaPorPagarRepository.class);
        devolucionRepository = mock(DevolucionProveedorRepository.class);
        servicio = new OrdenCompraService(ordenCompraRepository, requisicionRepository,
                new ReglasOrdenCompra(), gestionMaestra, inventario, secuencias, usuarioActual,
                eventos, notificaciones, generadorPdf, new OrdenCompraMapper(gestionMaestra),
                recepcionRepository, cuentaPorPagarRepository, devolucionRepository);
        when(usuarioActual.id()).thenReturn(7L);
        when(gestionMaestra.consultarProducto(anyLong()))
                .thenAnswer(invocacion -> producto(invocacion.getArgument(0)));
        when(gestionMaestra.consultarProveedor(anyLong()))
                .thenAnswer(invocacion -> proveedor(invocacion.getArgument(0)));
        when(gestionMaestra.consultarAlmacen(anyLong()))
                .thenAnswer(invocacion -> almacen(invocacion.getArgument(0)));
        when(gestionMaestra.consultarDepartamentoPorCodigo("DEP-LOG")).thenReturn(9L);
        when(ordenCompraRepository.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    @DisplayName("Crear sin cuerpo o sin detalles lanza IllegalArgumentException")
    void crearSinDetallesLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(null));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.crear(new OrdenCompraInputDto(5L, List.of())));
        verify(ordenCompraRepository, never()).save(any());
    }

    @Test
    @DisplayName("CA-009.1-1: Crear genera folio, valida proveedor y producto y queda en borrador")
    void crearGeneraFolioYQuedaEnBorrador() {
        when(secuencias.generarFolio("ORDEN_COMPRA", "OC")).thenReturn("OC-000001");

        var resultado = servicio.crear(new OrdenCompraInputDto(5L,
                List.of(new DetalleOCInputDto(1L, 10, new BigDecimal("100.00")))));

        assertEquals("OC-000001", resultado.numero());
        assertEquals(EstadoOrdenCompra.BORRADOR, resultado.estado());
        assertEquals(5L, resultado.proveedorId());
        assertEquals(new BigDecimal("1160.00"), resultado.total());
        assertEquals(1, resultado.detalles().size());
        assertEquals("SKU-1", resultado.detalles().get(0).sku());
        verify(gestionMaestra).consultarProveedor(5L);
        // Una vez para validar el producto y otra al mapear la respuesta.
        verify(gestionMaestra, times(2)).consultarProducto(1L);
        ArgumentCaptor<OrdenCompra> captor = ArgumentCaptor.forClass(OrdenCompra.class);
        verify(ordenCompraRepository).save(captor.capture());
        assertEquals(9L, captor.getValue().getDepartamentoId());
        assertEquals(7L, captor.getValue().getCreadaPorUsuarioId());
    }

    @Test
    @DisplayName("Actualizar borrador reemplaza proveedor y detalles")
    void actualizarBorradorReemplazaProveedorYDetalles() {
        OrdenCompra orden = ordenConDetalle("OC-000002", 3L);
        when(ordenCompraRepository.findById(20L)).thenReturn(Optional.of(orden));

        var resultado = servicio.actualizarBorrador(20L, new OrdenCompraInputDto(5L,
                List.of(new DetalleOCInputDto(2L, 4, new BigDecimal("50.00")))));

        assertEquals(5L, resultado.proveedorId());
        assertEquals(1, resultado.detalles().size());
        assertEquals(2L, resultado.detalles().get(0).productoId());
        assertEquals(EstadoOrdenCompra.BORRADOR, resultado.estado());
        verify(gestionMaestra).consultarProveedor(5L);
        // Una vez para validar el producto y otra al mapear la respuesta.
        verify(gestionMaestra, times(2)).consultarProducto(2L);
        verify(ordenCompraRepository).save(orden);
    }

    @Test
    @DisplayName("CA-009-3 / RN-C05: solo se puede modificar una orden en borrador")
    void actualizarBorradorOrdenEmitidaLanza() {
        OrdenCompra orden = ordenConDetalle("OC-000003", 3L);
        orden.emitir();
        when(ordenCompraRepository.findById(20L)).thenReturn(Optional.of(orden));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> servicio.actualizarBorrador(20L, new OrdenCompraInputDto(5L,
                        List.of(new DetalleOCInputDto(2L, 4, new BigDecimal("50.00"))))));

        assertTrue(error.getMessage().contains("RN-C05"));
    }

    @Test
    @DisplayName("Actualizar borrador con id nulo lanza IllegalArgumentException")
    void actualizarBorradorIdNuloLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.actualizarBorrador(null, new OrdenCompraInputDto(5L,
                        List.of(new DetalleOCInputDto(1L, 1, new BigDecimal("1.00"))))));
    }

    @Test
    @DisplayName("Emitir una orden sin detalles lanza IllegalStateException")
    void emitirOrdenSinDetallesLanza() {
        OrdenCompra orden = new OrdenCompra("OC-000004", 5L, 1L);
        when(ordenCompraRepository.findById(21L)).thenReturn(Optional.of(orden));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> servicio.emitir(21L));

        assertEquals("La orden de compra debe tener detalles", error.getMessage());
        assertEquals(EstadoOrdenCompra.BORRADOR, orden.getEstado());
    }

    @Test
    @DisplayName("CA-009-2: Emitir orden válida la deja EMITIDA, registra precio y publica el evento")
    void emitirOrdenValidaRegistraPrecioYPublicaEvento() {
        OrdenCompra orden = ordenConDetalle("OC-000005", 5L);
        asignarId(orden, 22L);
        when(ordenCompraRepository.findById(22L)).thenReturn(Optional.of(orden));

        OrdenCompra emitida = servicio.emitir(22L);

        assertEquals(EstadoOrdenCompra.EMITIDA, emitida.getEstado());
        verify(gestionMaestra).registrarPrecio(5L, 1L, new BigDecimal("100.00"), 22L);
        verify(eventos).publicar(any(OrdenCompraEmitida.class));
        verify(notificaciones).enviarEmail(eq("ventas@proveedor5.com"),
                contains("OC-000005"), any());
    }

    @Test
    @DisplayName("Emitir no envía correo si el proveedor no tiene correo")
    void emitirSinCorreoNoNotifica() {
        OrdenCompra orden = ordenConDetalle("OC-000006", 5L);
        asignarId(orden, 23L);
        when(ordenCompraRepository.findById(23L)).thenReturn(Optional.of(orden));
        when(gestionMaestra.consultarProveedor(5L))
                .thenReturn(new ProveedorDto(5L, "Proveedor 5", "RFC", "Contacto",
                        "555", null, "Dirección", 30, true));

        servicio.emitir(23L);

        verify(eventos).publicar(any(OrdenCompraEmitida.class));
        verify(notificaciones, never()).enviarEmail(any(), any(), any());
    }

    @Test
    @DisplayName("Emitir con id nulo o inexistente lanza")
    void emitirIdNuloOInexistenteLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.emitir(null));
        when(ordenCompraRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> servicio.emitir(404L));
    }

    @Test
    @DisplayName("Cancelar una orden RECIBIDA lanza IllegalStateException")
    void cancelarOrdenRecibidaLanza() {
        OrdenCompra orden = ordenConDetalle("OC-000007", 5L);
        orden.emitir();
        DetalleOC detalle = orden.getDetalles().get(0);
        asignarId(detalle, 500L);
        Recepcion recepcion = new Recepcion("REC-000099", orden, 2L, 7L);
        recepcion.agregarDetalle(new DetalleRecepcion(detalle, 10, new BigDecimal("100.00"),
                EstadoCalidad.ACEPTADA, null));
        recepcion.confirmar();
        orden.agregarRecepcion(recepcion);
        orden.actualizarEstadoRecepcion();
        assertEquals(EstadoOrdenCompra.RECIBIDA, orden.getEstado());
        when(ordenCompraRepository.findById(24L)).thenReturn(Optional.of(orden));

        assertThrows(IllegalStateException.class, () -> servicio.cancelar(24L));
        verify(ordenCompraRepository, never()).save(any());
    }

    @Test
    @DisplayName("Cancelar una orden emitida la deja CANCELADA")
    void cancelarOrdenEmitidaLaDejaCancelada() {
        OrdenCompra orden = ordenConDetalle("OC-000008", 5L);
        orden.emitir();
        when(ordenCompraRepository.findById(25L)).thenReturn(Optional.of(orden));

        var resultado = servicio.cancelar(25L);

        assertEquals(EstadoOrdenCompra.CANCELADA, resultado.estado());
        verify(ordenCompraRepository).save(orden);
    }

    @Test
    @DisplayName("GenerarPdf arma los datos de la orden y usa la plantilla")
    void generarPdfArmaDatosDeLaOrden() {
        OrdenCompra orden = ordenConDetalle("OC-000009", 5L);
        when(ordenCompraRepository.findById(26L)).thenReturn(Optional.of(orden));
        when(generadorPdf.generar(eq("orden-compra"), any())).thenReturn(new byte[] {1, 2, 3});

        byte[] resultado = servicio.generarPdf(26L);

        assertEquals(3, resultado.length);
        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(generadorPdf).generar(eq("orden-compra"), captor.capture());
        assertEquals("OC-000009", captor.getValue().get("numero"));
        assertEquals("Proveedor 5", captor.getValue().get("proveedor"));
        assertEquals(new BigDecimal("1000.00"), captor.getValue().get("subtotal"));
        assertEquals(new BigDecimal("160.00"), captor.getValue().get("iva"));
        assertEquals(new BigDecimal("1160.00"), captor.getValue().get("total"));
    }

    @Test
    @DisplayName("Obtener con id nulo o inexistente lanza")
    void obtenerIdNuloOInexistenteLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.obtener(null));
        when(ordenCompraRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> servicio.obtener(404L));
    }

    @Test
    @DisplayName("Obtener devuelve la orden con sus detalles")
    void obtenerDevuelveOrden() {
        OrdenCompra orden = ordenConDetalle("OC-000010", 5L);
        when(ordenCompraRepository.findById(27L)).thenReturn(Optional.of(orden));

        var resultado = servicio.obtener(27L);

        assertEquals("OC-000010", resultado.numero());
        assertEquals(1, resultado.detalles().size());
        assertEquals(new BigDecimal("1160.00"), resultado.total());
    }

    @Test
    @DisplayName("Recibir sin datos o con id nulo lanza IllegalArgumentException")
    void recibirSinDatosLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.recibir(null, null));
        assertThrows(IllegalArgumentException.class, () -> servicio.recibir(40L, null));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.recibir(40L, new RecepcionInputDto(2L, List.of())));
    }

    @Test
    @DisplayName("CA-010-2: Recibir con cantidad mayor a la pendiente lanza IllegalArgumentException")
    void recibirCantidadMayorAPendienteLanza() {
        OrdenCompra orden = ordenConDetalle("OC-000011", 5L);
        orden.emitir();
        asignarId(orden, 40L);
        asignarId(orden.getDetalles().get(0), 500L);
        when(ordenCompraRepository.findById(40L)).thenReturn(Optional.of(orden));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> servicio.recibir(40L, new RecepcionInputDto(2L,
                        List.of(new RecepcionDetalleInputDto(500L, 11, null, null, null)))));

        assertEquals("La cantidad recibida supera la cantidad pendiente", error.getMessage());
        verify(recepcionRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("RN-C07: una línea rechazada sin motivo lanza IllegalArgumentException")
    void recibirLineaRechazadaSinMotivoLanza() {
        OrdenCompra orden = ordenConDetalle("OC-000012", 5L);
        orden.emitir();
        asignarId(orden, 40L);
        asignarId(orden.getDetalles().get(0), 500L);
        when(ordenCompraRepository.findById(40L)).thenReturn(Optional.of(orden));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> servicio.recibir(40L, new RecepcionInputDto(2L,
                        List.of(new RecepcionDetalleInputDto(500L, 5, null,
                                EstadoCalidad.RECHAZADA, null)))));

        assertTrue(error.getMessage().contains("RN-C07"));
        verify(recepcionRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Recibir contra una orden CANCELADA no admite nuevas recepciones")
    void recibirOrdenCanceladaLanza() {
        OrdenCompra orden = ordenConDetalle("OC-000013", 5L);
        orden.cancelar();
        asignarId(orden, 40L);
        when(ordenCompraRepository.findById(40L)).thenReturn(Optional.of(orden));

        assertThrows(IllegalStateException.class,
                () -> servicio.recibir(40L, new RecepcionInputDto(2L,
                        List.of(new RecepcionDetalleInputDto(1L, 1, null, null, null)))));
    }

    @Test
    @DisplayName("CA-010-1 / CA-010-5: Recibir válida confirma, aplica inventario, crea cuenta por pagar y publica evento")
    void recibirValidaConfirmaYAplica() {
        OrdenCompra orden = ordenConDetalle("OC-000014", 5L);
        orden.emitir();
        asignarId(orden, 40L);
        asignarId(orden.getDetalles().get(0), 500L);
        when(ordenCompraRepository.findById(40L)).thenReturn(Optional.of(orden));
        when(secuencias.generarFolio("RECEPCION", "REC")).thenReturn("REC-000001");
        when(recepcionRepository.saveAndFlush(any())).thenAnswer(invocacion -> {
            Recepcion recepcion = invocacion.getArgument(0);
            asignarId(recepcion, 70L);
            return recepcion;
        });
        when(recepcionRepository.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        var resultado = servicio.recibir(40L, new RecepcionInputDto(2L,
                List.of(new RecepcionDetalleInputDto(500L, 10, null, null, null))));

        assertEquals("REC-000001", resultado.numero());
        assertEquals(EstadoRecepcion.CONFIRMADA, resultado.estado());
        assertEquals(new BigDecimal("1160.00"), resultado.montoTotal());
        assertEquals(EstadoOrdenCompra.RECIBIDA, orden.getEstado());
        verify(gestionMaestra).consultarAlmacen(2L);
        verify(inventario).registrarEntradaCompra(1L, 2L, 10, new BigDecimal("100.00"), 70L, 7L);
        verify(cuentaPorPagarRepository).save(any(CuentaPorPagar.class));
        verify(eventos).publicar(any(RecepcionConfirmada.class));
    }

    @Test
    @DisplayName("CA-010-3 / RN-C07: recibir con diferencia de precio queda EN_REVISION sin aplicar")
    void recibirConDiferenciaDePrecioQuedaEnRevision() {
        OrdenCompra orden = ordenConDetalle("OC-000015", 5L);
        orden.emitir();
        asignarId(orden, 40L);
        asignarId(orden.getDetalles().get(0), 500L);
        when(ordenCompraRepository.findById(40L)).thenReturn(Optional.of(orden));
        when(secuencias.generarFolio("RECEPCION", "REC")).thenReturn("REC-000002");
        when(recepcionRepository.saveAndFlush(any())).thenAnswer(invocacion -> {
            Recepcion recepcion = invocacion.getArgument(0);
            asignarId(recepcion, 71L);
            return recepcion;
        });

        var resultado = servicio.recibir(40L, new RecepcionInputDto(2L,
                List.of(new RecepcionDetalleInputDto(500L, 10,
                        new BigDecimal("105.00"), null, null))));

        assertEquals(EstadoRecepcion.EN_REVISION, resultado.estado());
        verify(recepcionRepository, never()).save(any());
        verify(inventario, never()).registrarEntradaCompra(anyLong(), anyLong(), anyInt(),
                any(), any(), any());
        verify(cuentaPorPagarRepository, never()).save(any());
        verify(eventos, never()).publicar(any());
        assertEquals(EstadoOrdenCompra.EMITIDA, orden.getEstado());
    }

    @Test
    @DisplayName("Autorizar una recepción que no lo requiere lanza IllegalStateException")
    void autorizarRecepcionQueNoRequiereLanza() {
        OrdenCompra orden = ordenConDetalle("OC-000016", 5L);
        asignarId(orden, 40L);
        DetalleOC detalle = orden.getDetalles().get(0);
        Recepcion recepcion = recepcionConDetalle(orden, detalle);
        recepcion.confirmar();
        when(recepcionRepository.findById(71L)).thenReturn(Optional.of(recepcion));

        assertThrows(IllegalStateException.class, () -> servicio.autorizarRecepcion(71L));
        verify(recepcionRepository, never()).save(any());
    }

    @Test
    @DisplayName("RN-S11: el capturista no puede autorizar su propia recepción")
    void autorizarRecepcionPropiaLanza() {
        OrdenCompra orden = ordenConDetalle("OC-000017", 5L);
        asignarId(orden, 40L);
        Recepcion recepcion = recepcionConDetalle(orden, orden.getDetalles().get(0));
        when(recepcionRepository.findById(71L)).thenReturn(Optional.of(recepcion));
        when(usuarioActual.id()).thenReturn(7L);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> servicio.autorizarRecepcion(71L));

        assertTrue(error.getMessage().contains("RN-S11"));
        verify(inventario, never()).registrarEntradaCompra(anyLong(), anyLong(), anyInt(),
                any(), any(), any());
    }

    @Test
    @DisplayName("CA-013-1: Autorizar recepción válida la confirma y aplica inventario y cuenta por pagar")
    void autorizarRecepcionValidaConfirmaYAplica() {
        OrdenCompra orden = ordenConDetalle("OC-000018", 5L);
        orden.emitir();
        asignarId(orden, 40L);
        Recepcion recepcion = recepcionConDetalle(orden, orden.getDetalles().get(0));
        asignarId(recepcion, 71L);
        orden.agregarRecepcion(recepcion);
        when(recepcionRepository.findById(71L)).thenReturn(Optional.of(recepcion));
        when(recepcionRepository.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(usuarioActual.id()).thenReturn(9L);

        var resultado = servicio.autorizarRecepcion(71L);

        assertEquals(EstadoRecepcion.CONFIRMADA, resultado.estado());
        verify(inventario).registrarEntradaCompra(1L, 2L, 10, new BigDecimal("100.00"), 71L, 9L);
        verify(cuentaPorPagarRepository).save(any(CuentaPorPagar.class));
        verify(eventos).publicar(any(RecepcionConfirmada.class));
        assertEquals(EstadoOrdenCompra.RECIBIDA, orden.getEstado());
    }

    @Test
    @DisplayName("Autorizar una recepción inexistente lanza EntityNotFoundException")
    void autorizarRecepcionInexistenteLanza() {
        when(recepcionRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> servicio.autorizarRecepcion(404L));
    }

    @Test
    @DisplayName("Listar recepciones con id nulo u orden inexistente lanza")
    void listarRecepcionesOrdenInexistenteLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.listarRecepciones((Long) null));
        when(ordenCompraRepository.existsById(404L)).thenReturn(false);
        assertThrows(EntityNotFoundException.class,
                () -> servicio.listarRecepciones(404L));
    }

    @Test
    @DisplayName("Listar recepciones devuelve las recepciones de la orden")
    void listarRecepcionesDevuelveRecepciones() {
        OrdenCompra orden = ordenConDetalle("OC-000019", 5L);
        asignarId(orden, 50L);
        Recepcion recepcion = recepcionConDetalle(orden, orden.getDetalles().get(0));
        recepcion.confirmar();
        when(ordenCompraRepository.existsById(50L)).thenReturn(true);
        when(recepcionRepository.findAllByOrdenCompra_Id(50L)).thenReturn(List.of(recepcion));

        var resultado = servicio.listarRecepciones(50L);

        assertEquals(1, resultado.size());
        assertEquals("REC-000001", resultado.get(0).numero());
        assertEquals(EstadoRecepcion.CONFIRMADA, resultado.get(0).estado());
        assertEquals(50L, resultado.get(0).ordenCompraId());
        assertEquals(new BigDecimal("1160.00"), resultado.get(0).montoTotal());
    }

    @Test
    @DisplayName("Crear desde requisición no aprobada lanza IllegalStateException")
    void crearDesdeRequisicionNoAprobadaLanza() {
        Requisicion requisicion = new Requisicion("REQ-000001", 7L);
        requisicion.agregarDetalle(new DetalleRequisicion(1L, 10));
        when(requisicionRepository.findById(60L)).thenReturn(Optional.of(requisicion));

        assertThrows(IllegalStateException.class,
                () -> servicio.crearDesdeRequisicion(60L));
    }

    @Test
    @DisplayName("Crear desde requisición con producto sin proveedor principal lanza")
    void crearDesdeRequisicionSinProveedorPrincipalLanza() {
        Requisicion requisicion = requisicionAprobada();
        when(requisicionRepository.findById(60L)).thenReturn(Optional.of(requisicion));
        when(gestionMaestra.consultarProducto(1L))
                .thenReturn(new ProductoDto(1L, "SKU-1", "Producto 1", "pieza",
                        new BigDecimal("100.00"), new BigDecimal("16.00"), 1L, null,
                        10, 50, 5, null, true));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> servicio.crearDesdeRequisicion(60L));

        assertTrue(error.getMessage().contains("no tiene proveedor principal"));
    }

    @Test
    @DisplayName("CA-009-1: Crear desde requisición aprobada genera la orden y la marca convertida")
    void crearDesdeRequisicionAprobadaGeneraOrden() {
        Requisicion requisicion = requisicionAprobada();
        when(requisicionRepository.findById(60L)).thenReturn(Optional.of(requisicion));
        when(secuencias.generarFolio("ORDEN_COMPRA", "OC")).thenReturn("OC-000020");

        OrdenCompra orden = servicio.crearDesdeRequisicion(60L);

        assertEquals("OC-000020", orden.getNumero());
        assertEquals(5L, orden.getProveedorId());
        assertEquals(EstadoOrdenCompra.BORRADOR, orden.getEstado());
        assertEquals(1, orden.getDetalles().size());
        assertEquals(EstadoRequisicion.CONVERTIDA, requisicion.getEstado());
        verify(ordenCompraRepository).save(orden);
    }

    @Test
    @DisplayName("Listar órdenes con estado inválido lanza IllegalArgumentException")
    void listarEstadoInvalidoLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.listar(FiltroBusqueda.predeterminado(), "ESTADO_FANTASMA", null));
    }

    @Test
    @DisplayName("Listar órdenes devuelve el resumen paginado")
    void listarDevuelveResumen() {
        OrdenCompra orden = ordenConDetalle("OC-000021", 5L);
        when(ordenCompraRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(orden), PageRequest.of(0, 10), 1));

        var resultado = servicio.listar(FiltroBusqueda.predeterminado(), null, null);

        assertEquals(1, resultado.contenido().size());
        assertEquals("OC-000021", resultado.contenido().get(0).numero());
    }

    @Test
    @DisplayName("La lectura contable de una recepción separa base e IVA")
    void consultarRecepcionSeparaBaseIva() {
        OrdenCompra orden = ordenConDetalle("OC-000022", 5L);
        Recepcion recepcion = recepcionConDetalle(orden, orden.getDetalles().get(0));
        when(recepcionRepository.findById(1L)).thenReturn(Optional.of(recepcion));

        RecepcionContableDto dto = servicio.consultarRecepcion(1L);

        assertEquals(5L, dto.proveedorId());
        assertEquals(new BigDecimal("1000.00"), dto.base());
        assertEquals(new BigDecimal("160.00"), dto.iva());
        assertEquals(new BigDecimal("1160.00"), dto.total());
    }

    @Test
    @DisplayName("La lectura contable de una orden de compra expone base e IVA")
    void consultarOrdenSeparaBaseIva() {
        when(ordenCompraRepository.findById(1L))
                .thenReturn(Optional.of(ordenConDetalle("OC-000023", 5L)));

        OrdenContableDto dto = servicio.consultarOrden(1L);

        assertEquals(new BigDecimal("1000.00"), dto.base());
        assertEquals(new BigDecimal("160.00"), dto.iva());
        assertEquals(new BigDecimal("1160.00"), dto.total());
    }

    @Test
    @DisplayName("La lectura contable de una devolución usa precio recibido y tasa")
    void consultarDevolucionSeparaBaseIva() {
        OrdenCompra orden = ordenConDetalle("OC-000024", 5L);
        Recepcion recepcion = recepcionConDetalle(orden, orden.getDetalles().get(0));
        DetalleRecepcion detalle = recepcion.getDetalles().get(0);
        DevolucionProveedor devolucion = new DevolucionProveedor("DEV-000001", detalle, 3,
                "Dañado", 7L);
        asignarId(devolucion, 99L);
        when(devolucionRepository.findById(99L)).thenReturn(Optional.of(devolucion));

        DevolucionContableDto dto = servicio.consultarDevolucion(99L);

        assertEquals(new BigDecimal("300.00"), dto.base());
        assertEquals(new BigDecimal("48.00"), dto.iva());
        assertEquals(new BigDecimal("348.00"), dto.total());
    }

    @Test
    @DisplayName("CA-010-4: Una línea rechazada no genera entrada de inventario ni cuenta por pagar")
    void recibirLineaRechazadaNoGeneraEntrada() {
        OrdenCompra orden = ordenConDetalle("OC-000018", 5L);
        orden.emitir();
        asignarId(orden, 40L);
        asignarId(orden.getDetalles().get(0), 500L);
        when(ordenCompraRepository.findById(40L)).thenReturn(Optional.of(orden));
        when(secuencias.generarFolio("RECEPCION", "REC")).thenReturn("REC-000010");
        when(recepcionRepository.saveAndFlush(any())).thenAnswer(invocacion -> {
            Recepcion recepcion = invocacion.getArgument(0);
            asignarId(recepcion, 72L);
            return recepcion;
        });
        when(recepcionRepository.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));

        var resultado = servicio.recibir(40L, new RecepcionInputDto(2L,
                List.of(new RecepcionDetalleInputDto(500L, 10, null,
                        EstadoCalidad.RECHAZADA, "Producto dañado en maniobra"))));

        assertEquals(EstadoRecepcion.CONFIRMADA, resultado.estado());
        verify(inventario, never()).registrarEntradaCompra(anyLong(), anyLong(), anyInt(),
                any(), any(), any());
        verify(cuentaPorPagarRepository, never()).save(any());
        verify(eventos).publicar(any(RecepcionConfirmada.class));
    }

    private static Requisicion requisicionAprobada() {
        Requisicion requisicion = new Requisicion("REQ-000002", 7L);
        requisicion.agregarDetalle(new DetalleRequisicion(1L, 10));
        requisicion.aprobar(8L);
        return requisicion;
    }

    private static Recepcion recepcionConDetalle(OrdenCompra orden, DetalleOC detalle) {
        Recepcion recepcion = new Recepcion("REC-000001", orden, 2L, 7L);
        recepcion.agregarDetalle(new DetalleRecepcion(detalle, 10, new BigDecimal("100.00"),
                EstadoCalidad.ACEPTADA, null));
        return recepcion;
    }

    private static OrdenCompra ordenConDetalle(String numero, Long proveedorId) {
        OrdenCompra orden = new OrdenCompra(numero, proveedorId, 1L);
        orden.agregarDetalle(new DetalleOC(1L, 10, new BigDecimal("100.00"),
                new BigDecimal("16.00")));
        return orden;
    }

    private static ProductoDto producto(Long id) {
        return new ProductoDto(id, "SKU-" + id, "Producto " + id, "pieza",
                new BigDecimal("100.00"), new BigDecimal("16.00"), 1L, 5L,
                10, 50, 5, null, true);
    }

    private static ProveedorDto proveedor(Long id) {
        return new ProveedorDto(id, "Proveedor " + id, "RFC-" + id, "Contacto",
                "555-" + id, "ventas@proveedor" + id + ".com", "Dirección", 30, true);
    }

    private static AlmacenDto almacen(Long id) {
        return new AlmacenDto(id, "ALM-" + id, "Almacén " + id, "Norte", 1000, true);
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
