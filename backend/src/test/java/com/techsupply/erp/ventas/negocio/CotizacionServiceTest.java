package com.techsupply.erp.ventas.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProductoDto;
import com.techsupply.erp.maestra.dominio.Cliente;
import com.techsupply.erp.maestra.dominio.Empleado;
import com.techsupply.erp.maestra.dominio.Producto;
import com.techsupply.erp.ventas.api.CotizacionInputDto;
import com.techsupply.erp.ventas.api.DetalleCotizacionInputDto;
import com.techsupply.erp.ventas.datos.CotizacionRepository;
import com.techsupply.erp.ventas.datos.ReferenciasVentas;
import com.techsupply.erp.ventas.dominio.Cotizacion;
import com.techsupply.erp.ventas.dominio.DetalleCotizacion;
import com.techsupply.erp.ventas.dominio.EstadoCotizacion;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CotizacionServiceTest {

    private CotizacionRepository cotizacionRepository;
    private ReferenciasVentas referencias;
    private GestionMaestraApi gestionMaestraApi;
    private GeneradorSecuenciasService generadorSecuencias;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private CotizacionService servicio;

    @BeforeEach
    void preparar() {
        cotizacionRepository = mock(CotizacionRepository.class);
        referencias = mock(ReferenciasVentas.class);
        gestionMaestraApi = mock(GestionMaestraApi.class);
        generadorSecuencias = mock(GeneradorSecuenciasService.class);
        validador = new ValidadorNegocio();
        auditoria = mock(ServicioAuditoria.class);

        servicio = new CotizacionService(cotizacionRepository, referencias, gestionMaestraApi,
                generadorSecuencias, validador, auditoria);

        when(cotizacionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(generadorSecuencias.generarFolio("COTIZACION", "COT")).thenReturn("COT-000001");

        Empleado empleadoRef = crearEmpleado(2L);
        Producto productoRef = crearProducto(10L);
        when(referencias.cliente(1L)).thenReturn(new Cliente(1L));
        when(referencias.empleado(2L)).thenReturn(empleadoRef);
        when(referencias.producto(10L)).thenReturn(productoRef);
    }

    @Test
    @DisplayName("Crea cotización en BORRADOR tomando precio e IVA del catálogo de productos")
    void crearEnBorradorConPrecioEIvaDelProducto() {
        when(gestionMaestraApi.consultarCliente(1L)).thenReturn(clienteActivo(1L));
        when(gestionMaestraApi.consultarProductos(List.of(10L))).thenReturn(List.of(
                productoDto(10L, "LAP-001", new BigDecimal("1000.00"), new BigDecimal("16.00"), true)));

        var input = new CotizacionInputDto(1L, 2L, LocalDate.now().plusDays(15),
                List.of(new DetalleCotizacionInputDto(10L, 2, new BigDecimal("10.00"))));

        var resultado = servicio.crear(input);

        assertEquals("COT-000001", resultado.numero());
        assertEquals(EstadoCotizacion.BORRADOR, resultado.estado());
        // 2 * 1000 = 2000; -10% desc = 1800 subtotal; +16% IVA (288) = 2088.00
        assertEquals(new BigDecimal("2088.00"), resultado.total());
        assertEquals(1, resultado.detalles().size());
        verify(auditoria).registrar(any(), eq(null), any(), eq(AccionAuditoria.CREAR));
    }

    @Test
    @DisplayName("Rechaza crear cotización si el cliente o algún producto está inactivo")
    void rechazaClienteOProductoInactivo() {
        when(gestionMaestraApi.consultarCliente(1L)).thenReturn(
                new ClienteDto(1L, "Inactivo", "RFC", null, null, null, null,
                        BigDecimal.TEN, 30, false));

        var input = new CotizacionInputDto(1L, 2L, LocalDate.now().plusDays(5),
                List.of(new DetalleCotizacionInputDto(10L, 1, BigDecimal.ZERO)));

        assertThrows(ExcepcionValidacion.class, () -> servicio.crear(input));

        when(gestionMaestraApi.consultarCliente(1L)).thenReturn(clienteActivo(1L));
        when(gestionMaestraApi.consultarProductos(List.of(10L))).thenReturn(List.of(
                productoDto(10L, "LAP-001", new BigDecimal("1000.00"), new BigDecimal("16.00"), false)));

        assertThrows(ExcepcionValidacion.class, () -> servicio.crear(input));
    }

    @Test
    @DisplayName("Transiciones de estado: BORRADOR -> VIGENTE -> CANCELADA / VENCIDA")
    void transicionesDeEstado() {
        Cotizacion cotizacion = cotizacionConDetalle(LocalDate.now().plusDays(10));
        when(cotizacionRepository.findById(5L)).thenReturn(Optional.of(cotizacion));

        var vigente = servicio.hacerVigente(5L);
        assertEquals(EstadoCotizacion.VIGENTE, vigente.estado());

        var vencida = servicio.vencer(5L);
        assertEquals(EstadoCotizacion.VENCIDA, vencida.estado());

        assertThrows(IllegalStateException.class, () -> servicio.cancelar(5L));

        Cotizacion borrador = cotizacionConDetalle(LocalDate.now().plusDays(10));
        when(cotizacionRepository.findById(6L)).thenReturn(Optional.of(borrador));
        var cancelada = servicio.cancelar(6L);
        assertEquals(EstadoCotizacion.CANCELADA, cancelada.estado());
    }

    @Test
    @DisplayName("Consultar cotización inexistente lanza EntityNotFoundException")
    void consultarInexistenteLanza() {
        when(cotizacionRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> servicio.obtenerPorId(999L));
    }

    private static Cotizacion cotizacionConDetalle(LocalDate vigencia) {
        Cotizacion c = new Cotizacion("COT-000010", new Cliente(1L), crearEmpleado(2L),
                LocalDate.now(), vigencia);
        c.agregarDetalle(new DetalleCotizacion(crearProducto(10L), 1,
                new BigDecimal("100.00"), BigDecimal.ZERO, new BigDecimal("16.00")));
        return c;
    }

    private static ClienteDto clienteActivo(Long id) {
        return new ClienteDto(id, "Cliente Test", "RFC", "Ana", "555", "a@b.com",
                "Dir", new BigDecimal("50000.00"), 30, true);
    }

    private static ProductoDto productoDto(Long id, String sku, BigDecimal precio,
            BigDecimal iva, boolean activo) {
        return new ProductoDto(id, sku, "Desc", "PZA", precio, iva, 1L, 1L,
                1, 5, 1, null, activo);
    }

    private static Empleado crearEmpleado(Long id) {
        Empleado e = mock(Empleado.class);
        when(e.getId()).thenReturn(id);
        return e;
    }

    private static Producto crearProducto(Long id) {
        Producto p = mock(Producto.class);
        when(p.getId()).thenReturn(id);
        return p;
    }
}
