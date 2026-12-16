package com.techsupply.erp.maestra.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.maestra.datos.AlmacenRepository;
import com.techsupply.erp.maestra.datos.ClienteRepository;
import com.techsupply.erp.maestra.datos.DepartamentoRepository;
import com.techsupply.erp.maestra.datos.HistorialPrecioProveedorRepository;
import com.techsupply.erp.maestra.datos.ProductoRepository;
import com.techsupply.erp.maestra.datos.ProveedorRepository;
import com.techsupply.erp.maestra.dominio.Cliente;
import com.techsupply.erp.maestra.dominio.Departamento;
import com.techsupply.erp.maestra.dominio.HistorialPrecioProveedor;
import com.techsupply.erp.maestra.dominio.LineaProducto;
import com.techsupply.erp.maestra.dominio.Producto;
import com.techsupply.erp.maestra.dominio.Proveedor;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class GestionMaestraFacadeTest {

    private ProductoRepository productoRepository;
    private ProveedorRepository proveedorRepository;
    private AlmacenRepository almacenRepository;
    private DepartamentoRepository departamentoRepository;
    private HistorialPrecioProveedorRepository historialPrecioRepository;
    private ClienteRepository clienteRepository;
    private GestionMaestraFacade facade;

    @BeforeEach
    void preparar() {
        productoRepository = mock(ProductoRepository.class);
        proveedorRepository = mock(ProveedorRepository.class);
        almacenRepository = mock(AlmacenRepository.class);
        departamentoRepository = mock(DepartamentoRepository.class);
        historialPrecioRepository = mock(HistorialPrecioProveedorRepository.class);
        clienteRepository = mock(ClienteRepository.class);
        facade = new GestionMaestraFacade(productoRepository, proveedorRepository,
                almacenRepository, departamentoRepository, historialPrecioRepository,
                clienteRepository);
    }

    @Test
    @DisplayName("Consultar producto devuelve el DTO con línea y proveedor")
    void consultarProductoDevuelveDto() {
        when(productoRepository.findById(5L)).thenReturn(Optional.of(producto()));

        var resultado = facade.consultarProducto(5L);

        assertEquals(5L, resultado.id());
        assertEquals("CMP-000001", resultado.sku());
        assertEquals("Procesador", resultado.descripcion());
        assertEquals(1L, resultado.lineaProductoId());
    }

    @Test
    @DisplayName("Consultar producto inexistente lanza EntityNotFoundException")
    void consultarProductoInexistenteLanza() {
        when(productoRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> facade.consultarProducto(404L));
    }

    @Test
    @DisplayName("Consultar productos con lista vacía o nula devuelve lista vacía sin consultar")
    void consultarProductosListaVaciaDevuelveListaVacia() {
        assertEquals(List.of(), facade.consultarProductos(List.of()));
        assertEquals(List.of(), facade.consultarProductos(null));
        verify(productoRepository, never()).findAllById(any());
    }

    @Test
    @DisplayName("Consultar productos en lote mapea los ids existentes")
    void consultarProductosMapeaIds() {
        when(productoRepository.findAllById(List.of(5L))).thenReturn(List.of(producto()));

        var resultado = facade.consultarProductos(List.of(5L));

        assertEquals(1, resultado.size());
        assertEquals("CMP-000001", resultado.get(0).sku());
    }

    @Test
    @DisplayName("Consultar proveedor devuelve el DTO")
    void consultarProveedorDevuelveDto() {
        when(proveedorRepository.findById(3L)).thenReturn(Optional.of(proveedor()));

        var resultado = facade.consultarProveedor(3L);

        assertEquals(3L, resultado.id());
        assertEquals("TechImport", resultado.nombre());
        assertEquals(30, resultado.diasCredito());
        assertEquals("ventas@techimport.com", resultado.correo());
    }

    @Test
    @DisplayName("Consultar proveedor inexistente lanza EntityNotFoundException")
    void consultarProveedorInexistenteLanza() {
        when(proveedorRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> facade.consultarProveedor(404L));
    }

    @Test
    @DisplayName("CA-002-2: Registrar precio guarda el historial del proveedor con la orden de compra")
    void registrarPrecioGuardaHistorial() {
        when(proveedorRepository.findById(3L)).thenReturn(Optional.of(proveedor()));
        when(productoRepository.findById(5L)).thenReturn(Optional.of(producto()));
        when(historialPrecioRepository.save(any()))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        facade.registrarPrecio(3L, 5L, new BigDecimal("99.50"), 88L);

        ArgumentCaptor<HistorialPrecioProveedor> captor =
                ArgumentCaptor.forClass(HistorialPrecioProveedor.class);
        verify(historialPrecioRepository).save(captor.capture());
        assertEquals(new BigDecimal("99.50"), captor.getValue().getPrecio());
        assertEquals(3L, captor.getValue().getProveedor().getId());
        assertEquals(5L, captor.getValue().getProducto().getId());
    }

    @Test
    @DisplayName("Registrar precio con datos inválidos lanza IllegalArgumentException")
    void registrarPrecioInvalidoLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> facade.registrarPrecio(null, 5L, new BigDecimal("1"), null));
        assertThrows(IllegalArgumentException.class,
                () -> facade.registrarPrecio(3L, 5L, new BigDecimal("-1"), null));
        verify(historialPrecioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Registrar precio con proveedor o producto inexistente lanza")
    void registrarPrecioInexistenteLanza() {
        when(proveedorRepository.findById(3L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> facade.registrarPrecio(3L, 5L, new BigDecimal("1"), null));

        when(proveedorRepository.findById(3L)).thenReturn(Optional.of(proveedor()));
        when(productoRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class,
                () -> facade.registrarPrecio(3L, 5L, new BigDecimal("1"), null));
    }

    @Test
    @DisplayName("Historial de precios devuelve los registros del proveedor")
    void historialPreciosDevuelveRegistros() {
        when(proveedorRepository.existsById(3L)).thenReturn(true);
        HistorialPrecioProveedor registro = new HistorialPrecioProveedor(proveedor(),
                producto(), new BigDecimal("99.50"), Instant.now(), 88L);
        asignarId(registro, 99L);
        when(historialPrecioRepository.findByProveedor_IdOrderByFechaDesc(3L))
                .thenReturn(List.of(registro));

        var resultado = facade.historialPrecios(3L);

        assertEquals(1, resultado.size());
        assertEquals(99L, resultado.get(0).id());
        assertEquals(3L, resultado.get(0).proveedorId());
        assertEquals(5L, resultado.get(0).productoId());
        assertEquals("CMP-000001", resultado.get(0).sku());
        assertEquals(new BigDecimal("99.50"), resultado.get(0).precio());
    }

    @Test
    @DisplayName("Historial de precios con proveedor nulo o inexistente lanza")
    void historialPreciosProveedorInvalidoLanza() {
        assertThrows(IllegalArgumentException.class, () -> facade.historialPrecios(null));
        when(proveedorRepository.existsById(404L)).thenReturn(false);
        assertThrows(EntityNotFoundException.class,
                () -> facade.historialPrecios(404L));
    }

    @Test
    @DisplayName("Consultar departamento por código devuelve su id")
    void consultarDepartamentoPorCodigoDevuelveId() {
        when(departamentoRepository.findByCodigo("DEP-LOG"))
                .thenReturn(Optional.of(departamento()));

        assertEquals(9L, facade.consultarDepartamentoPorCodigo("DEP-LOG"));
    }

    @Test
    @DisplayName("Consultar departamento con código nulo o inexistente lanza")
    void consultarDepartamentoInvalidoLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> facade.consultarDepartamentoPorCodigo(null));
        assertThrows(IllegalArgumentException.class,
                () -> facade.consultarDepartamentoPorCodigo("  "));
        when(departamentoRepository.findByCodigo("DEP-XXX")).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class,
                () -> facade.consultarDepartamentoPorCodigo("DEP-XXX"));
    }

    @Test
    @DisplayName("Buscar ids de producto con texto en blanco devuelve lista vacía")
    void buscarIdsProductoTextoEnBlancoDevuelveVacia() {
        assertEquals(List.of(), facade.buscarIdsProducto(null));
        assertEquals(List.of(), facade.buscarIdsProducto("  "));
        verify(productoRepository, never())
                .findAllBySkuContainingIgnoreCaseOrDescripcionContainingIgnoreCase(any(), any());
    }

    @Test
    @DisplayName("Buscar ids de producto por texto devuelve los ids coincidentes")
    void buscarIdsProductoDevuelveIds() {
        when(productoRepository
                .findAllBySkuContainingIgnoreCaseOrDescripcionContainingIgnoreCase("pro", "pro"))
                .thenReturn(List.of(producto()));

        assertEquals(List.of(5L), facade.buscarIdsProducto("pro"));
    }

    @Test
    @DisplayName("Consultar cliente devuelve el DTO")
    void consultarClienteDevuelveDto() {
        Cliente cliente = new Cliente("Cliente Demo", new BigDecimal("25000.00"), 30);
        cliente.actualizarDatos("Cliente Demo", "CDM010101AAA", "Ana", "555-0000",
                "ana@demo.com", "Centro 1", new BigDecimal("25000.00"), 30);
        asignarId(cliente, 12L);
        when(clienteRepository.findById(12L)).thenReturn(Optional.of(cliente));

        var resultado = facade.consultarCliente(12L);

        assertEquals(12L, resultado.id());
        assertEquals("Cliente Demo", resultado.nombre());
        assertEquals(new BigDecimal("25000.00"), resultado.limiteCredito());
        assertEquals(30, resultado.plazoCreditoDias());
    }

    @Test
    @DisplayName("Consultar cliente nulo o inexistente lanza excepción")
    void consultarClienteInvalidoLanza() {
        assertThrows(IllegalArgumentException.class, () -> facade.consultarCliente(null));
        when(clienteRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> facade.consultarCliente(404L));
    }

    @Test
    @DisplayName("La consulta de empleado no está soportada en maestra")
    void consultaEmpleadoNoSoportadaLanza() {
        assertThrows(UnsupportedOperationException.class, () -> facade.consultarEmpleado(1L));
    }

    private static LineaProducto linea() {
        LineaProducto linea = new LineaProducto("COMP", "Componentes", 1, "CMP", null, null);
        asignarId(linea, 1L);
        return linea;
    }

    private static Producto producto() {
        Producto producto = new Producto("CMP-000001", "Procesador", "pieza",
                new BigDecimal("3500.00"), new BigDecimal("16.00"), linea(), null,
                null, null, null, null);
        asignarId(producto, 5L);
        return producto;
    }

    private static Proveedor proveedor() {
        Proveedor proveedor = new Proveedor("TechImport", 30);
        proveedor.actualizarDatos("TechImport", "TIMP010101A1", "Ventas", "555-1001",
                "ventas@techimport.com", "Av. Industrial 123", 30);
        asignarId(proveedor, 3L);
        return proveedor;
    }

    private static Departamento departamento() {
        Departamento departamento = new Departamento("DEP-LOG", "Logística");
        asignarId(departamento, 9L);
        return departamento;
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
