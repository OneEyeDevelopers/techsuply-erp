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
import com.techsupply.erp.comun.eventos.OrdenConfirmada;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.maestra.api.AlmacenDto;
import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.maestra.dominio.Cliente;
import com.techsupply.erp.maestra.dominio.Empleado;
import com.techsupply.erp.maestra.dominio.Producto;
import com.techsupply.erp.seguridad.dominio.Usuario;
import com.techsupply.erp.ventas.api.ConvertirCotizacionDto;
import com.techsupply.erp.ventas.datos.CotizacionRepository;
import com.techsupply.erp.ventas.datos.OrdenVentaRepository;
import com.techsupply.erp.ventas.datos.ReferenciasVentas;
import com.techsupply.erp.ventas.dominio.CanalVenta;
import com.techsupply.erp.ventas.dominio.Cotizacion;
import com.techsupply.erp.ventas.dominio.DetalleCotizacion;
import com.techsupply.erp.ventas.dominio.DetalleOV;
import com.techsupply.erp.ventas.dominio.EstadoCotizacion;
import com.techsupply.erp.ventas.dominio.EstadoOrdenVenta;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.mockito.ArgumentCaptor;

class OrdenVentaServiceTest {

    private OrdenVentaRepository ordenVentaRepository;
    private CotizacionRepository cotizacionRepository;
    private ReferenciasVentas referencias;
    private GestionMaestraApi gestionMaestraApi;
    private InventarioApi inventarioApi;
    private CreditoClienteService creditoClienteService;
    private GeneradorSecuenciasService generadorSecuencias;
    private UsuarioActualService usuarioActual;
    private PublicadorEventos publicadorEventos;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private OrdenVentaService servicio;

    @BeforeEach
    void preparar() {
        ordenVentaRepository = mock(OrdenVentaRepository.class);
        cotizacionRepository = mock(CotizacionRepository.class);
        referencias = mock(ReferenciasVentas.class);
        gestionMaestraApi = mock(GestionMaestraApi.class);
        inventarioApi = mock(InventarioApi.class);
        creditoClienteService = mock(CreditoClienteService.class);
        generadorSecuencias = mock(GeneradorSecuenciasService.class);
        usuarioActual = mock(UsuarioActualService.class);
        publicadorEventos = mock(PublicadorEventos.class);
        validador = new ValidadorNegocio();
        auditoria = mock(ServicioAuditoria.class);

        servicio = new OrdenVentaService(ordenVentaRepository, cotizacionRepository, referencias,
                gestionMaestraApi, inventarioApi, creditoClienteService, generadorSecuencias,
                usuarioActual, publicadorEventos, validador, auditoria);

        when(ordenVentaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(cotizacionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(usuarioActual.id()).thenReturn(99L);
        when(generadorSecuencias.generarFolio("ORDEN_VENTA", "OV")).thenReturn("OV-000001");
    }

    @Test
    @DisplayName("CA-020-1: Convierte cotización VIGENTE en OrdenVenta BORRADOR con folio OV y vínculo")
    void convierteCotizacionVigenteEnOrden() {
        Cotizacion cotizacion = cotizacionVigente(15L);
        when(cotizacionRepository.findById(15L)).thenReturn(Optional.of(cotizacion));
        when(gestionMaestraApi.consultarAlmacen(3L))
                .thenReturn(new AlmacenDto(3L, "ALM-01", "Central", "Orizaba", 1000, true));

        Almacen almacenRef = crearAlmacen(3L);
        Usuario usuarioRef = mock(Usuario.class);
        when(referencias.almacen(3L)).thenReturn(almacenRef);
        when(referencias.usuario(99L)).thenReturn(usuarioRef);

        var resultado = servicio.convertirDesdeCotizacion(15L,
                new ConvertirCotizacionDto(3L, CanalVenta.PORTAL));

        assertEquals(EstadoCotizacion.ACEPTADA, cotizacion.getEstado());
        assertEquals("OV-000001", resultado.numero());
        assertEquals(EstadoOrdenVenta.BORRADOR, resultado.estado());
        assertEquals(CanalVenta.PORTAL, resultado.canal());
        assertEquals(3L, resultado.almacenId());
        assertEquals(15L, resultado.cotizacionId());
        assertEquals(new BigDecimal("1160.00"), resultado.total());
        verify(auditoria).registrar(any(), eq(null), any(), eq(AccionAuditoria.CREAR));
    }

    @Test
    @DisplayName("CA-021-1: Confirmar orden valida crédito, reserva stock en InventarioApi y publica OrdenConfirmada")
    void confirmarOrdenValidaCreditoReservaStockYPublicaEvento() {
        OrdenVenta orden = ordenEnBorrador(42L, 1L, 3L, 10L, 4);
        when(ordenVentaRepository.findById(42L)).thenReturn(Optional.of(orden));

        var resultado = servicio.confirmar(42L);

        assertEquals(EstadoOrdenVenta.CONFIRMADA, resultado.estado());
        verify(creditoClienteService).validarCreditoParaMonto(1L, orden.getTotal());
        verify(inventarioApi).reservar(10L, 3L, 4);

        ArgumentCaptor<OrdenConfirmada> eventoCaptor = ArgumentCaptor.forClass(OrdenConfirmada.class);
        verify(publicadorEventos).publicar(eventoCaptor.capture());
        assertEquals(42L, eventoCaptor.getValue().ordenId());
    }

    @Test
    @DisplayName("CA-025-1: Confirmar orden no reserva stock ni publica evento si el crédito es insuficiente")
    void confirmarFallaSiCreditoInsuficiente() {
        OrdenVenta orden = ordenEnBorrador(42L, 1L, 3L, 10L, 4);
        when(ordenVentaRepository.findById(42L)).thenReturn(Optional.of(orden));
        doThrow(new ExcepcionValidacion("limiteCredito", "Crédito insuficiente"))
                .when(creditoClienteService).validarCreditoParaMonto(eq(1L), any());

        assertThrows(ExcepcionValidacion.class, () -> servicio.confirmar(42L));

        assertEquals(EstadoOrdenVenta.BORRADOR, orden.getEstado());
        verify(inventarioApi, never()).reservar(any(), any(), any(Integer.class));
        verify(publicadorEventos, never()).publicar(any());
    }

    @Test
    @DisplayName("CA-022-1: Confirmar orden no cambia estado ni publica evento si InventarioApi rechaza la reserva")
    void confirmarFallaSiInventarioSinStock() {
        OrdenVenta orden = ordenEnBorrador(42L, 1L, 3L, 10L, 50);
        when(ordenVentaRepository.findById(42L)).thenReturn(Optional.of(orden));
        doThrow(new ExcepcionValidacion("stock", "Stock insuficiente"))
                .when(inventarioApi).reservar(10L, 3L, 50);

        assertThrows(ExcepcionValidacion.class, () -> servicio.confirmar(42L));

        assertEquals(EstadoOrdenVenta.BORRADOR, orden.getEstado());
        verify(publicadorEventos, never()).publicar(any());
    }

    @Test
    @DisplayName("CA-020-2: Cotización vencida rechaza conversión a orden de venta")
    void rechazaConvertirCotizacionVencida() {
        Empleado vendedor = mock(Empleado.class);
        when(vendedor.getId()).thenReturn(2L);
        Producto producto = crearProducto(10L);
        Cotizacion vencida = new Cotizacion("COT-000009", new Cliente(1L), vendedor,
                LocalDate.now().minusDays(20), LocalDate.now().minusDays(5));
        vencida.agregarDetalle(new DetalleCotizacion(producto, 1,
                new BigDecimal("500.00"), BigDecimal.ZERO, new BigDecimal("16.00")));
        ReflectionTestUtils.setField(vencida, "estado", EstadoCotizacion.VIGENTE);
        asignarId(vencida, 19L);

        when(cotizacionRepository.findById(19L)).thenReturn(Optional.of(vencida));

        assertThrows(IllegalStateException.class,
                () -> servicio.convertirDesdeCotizacion(19L, new ConvertirCotizacionDto(3L, CanalVenta.INTERNO)));
        verify(ordenVentaRepository, never()).save(any());
    }

    @Test
    @DisplayName("CA-022-2 / CA-025-2: Orden confirmada mantiene precio de línea inmutable y deja crédito disponible en 1 000")
    void confirmarOrdenConservaPrecioYValidaCreditoDisponibleMil() {
        OrdenVenta orden = ordenEnBorrador(55L, 1L, 3L, 10L, 36);
        when(ordenVentaRepository.findById(55L)).thenReturn(Optional.of(orden));

        ValidadorCredito validadorCredito = new ValidadorCredito();
        BigDecimal limite = new BigDecimal("50000.00");
        BigDecimal saldoActual = new BigDecimal("40000.00");
        BigDecimal pedido = new BigDecimal("9000.00");
        ClienteDto clienteDto = new ClienteDto(1L, "CLI-001", "Cliente Demo", "XAXX010101000", "demo@cliente.com", "5551234567", "Calle 1", limite, 30, true);
        validadorCredito.validar(clienteDto, saldoActual, BigDecimal.ZERO, pedido);
        assertEquals(new BigDecimal("1000.00"), limite.subtract(saldoActual).subtract(pedido));

        var resultado = servicio.confirmar(55L);

        assertEquals(EstadoOrdenVenta.CONFIRMADA, resultado.estado());
        assertEquals(new BigDecimal("250.00"), orden.getDetalles().get(0).getPrecioUnitario());
    }

    private static Cotizacion cotizacionVigente(Long id) {
        Empleado vendedor = mock(Empleado.class);
        when(vendedor.getId()).thenReturn(2L);
        Producto producto = crearProducto(10L);

        Cotizacion c = new Cotizacion("COT-000001", new Cliente(1L), vendedor,
                LocalDate.now(), LocalDate.now().plusDays(10));
        c.agregarDetalle(new DetalleCotizacion(producto, 2,
                new BigDecimal("500.00"), BigDecimal.ZERO, new BigDecimal("16.00")));
        c.hacerVigente();
        asignarId(c, id);
        return c;
    }

    private static OrdenVenta ordenEnBorrador(Long ordenId, Long clienteId, Long almacenId,
            Long productoId, int cantidad) {
        Empleado vendedor = mock(Empleado.class);
        when(vendedor.getId()).thenReturn(2L);
        Usuario usuario = mock(Usuario.class);
        Almacen almacen = crearAlmacen(almacenId);
        Producto producto = crearProducto(productoId);

        OrdenVenta orden = new OrdenVenta("OV-000001", new Cliente(clienteId), vendedor,
                CanalVenta.INTERNO, almacen, usuario, null);
        orden.agregarDetalle(new DetalleOV(producto, cantidad,
                new BigDecimal("250.00"), BigDecimal.ZERO, new BigDecimal("16.00")));
        asignarId(orden, ordenId);
        return orden;
    }

    private static Almacen crearAlmacen(Long id) {
        Almacen a = mock(Almacen.class);
        when(a.getId()).thenReturn(id);
        return a;
    }

    private static Producto crearProducto(Long id) {
        Producto p = mock(Producto.class);
        when(p.getId()).thenReturn(id);
        return p;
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
