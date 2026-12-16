package com.techsupply.erp.maestra.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.maestra.api.ProductoInputDto;
import com.techsupply.erp.maestra.datos.LineaProductoRepository;
import com.techsupply.erp.maestra.datos.ProductoRepository;
import com.techsupply.erp.maestra.datos.ProveedorRepository;
import com.techsupply.erp.maestra.dominio.LineaProducto;
import com.techsupply.erp.maestra.dominio.Producto;
import com.techsupply.erp.maestra.dominio.Proveedor;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class ProductoServiceTest {

    private ProductoRepository repositorio;
    private LineaProductoRepository lineaProductoRepository;
    private ProveedorRepository proveedorRepository;
    private GeneradorSecuenciasService secuencias;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private ProductoService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(ProductoRepository.class);
        lineaProductoRepository = mock(LineaProductoRepository.class);
        proveedorRepository = mock(ProveedorRepository.class);
        secuencias = mock(GeneradorSecuenciasService.class);
        validador = mock(ValidadorNegocio.class);
        auditoria = mock(ServicioAuditoria.class);
        servicio = new ProductoService(repositorio, lineaProductoRepository,
                proveedorRepository, secuencias, validador, auditoria);
        when(repositorio.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(proveedorRepository.findById(anyLong()))
                .thenAnswer(invocacion -> {
                    Proveedor proveedor = new Proveedor("TechImport", 30);
                    asignarId(proveedor, invocacion.getArgument(0));
                    return Optional.of(proveedor);
                });
    }

    @Test
    @DisplayName("CA-001-1: Crear producto sin SKU genera uno automático con prefijo de línea raíz")
    void crearGeneraSkuAutomaticoConPrefijoDeLineaRaiz() {
        LineaProducto raiz = lineaRaiz();
        LineaProducto sublinea = subLinea(raiz);
        when(lineaProductoRepository.findById(2L)).thenReturn(Optional.of(sublinea));
        when(secuencias.generarFolio("SKU-CMP", "CMP")).thenReturn("CMP-000007");

        var resultado = servicio.crear(input(null, "Procesador", 2L));

        assertEquals("CMP-000007", resultado.sku());
        assertEquals("Procesador", resultado.descripcion());
        assertEquals(2L, resultado.lineaProductoId());
        assertEquals(3L, resultado.proveedorPrincipalId());
        assertTrue(resultado.activo());
        verify(secuencias).generarFolio("SKU-CMP", "CMP");
        verify(auditoria).registrar(any(), eq(null), any(), eq(AccionAuditoria.CREAR));
    }

    @Test
    @DisplayName("Crear respeta el SKU proporcionado por el usuario")
    void crearRespetaSkuProporcionado() {
        when(lineaProductoRepository.findById(1L)).thenReturn(Optional.of(lineaRaiz()));

        var resultado = servicio.crear(input("X-123", "Procesador", 1L));

        assertEquals("X-123", resultado.sku());
        verify(secuencias, never()).generarFolio(any(), any());
    }

    @Test
    @DisplayName("CA-001-3: Crear con descripción en blanco lanza IllegalArgumentException")
    void crearConDescripcionEnBlancoLanza() {
        when(lineaProductoRepository.findById(1L)).thenReturn(Optional.of(lineaRaiz()));
        when(secuencias.generarFolio("SKU-CMP", "CMP")).thenReturn("CMP-000001");

        assertThrows(IllegalArgumentException.class,
                () -> servicio.crear(input(null, "  ", 1L)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("Crear con línea inexistente lanza EntityNotFoundException")
    void crearConLineaInexistenteLanza() {
        when(lineaProductoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> servicio.crear(input(null, "Procesador", 99L)));
    }

    @Test
    @DisplayName("Crear con cuerpo nulo lanza IllegalArgumentException")
    void crearConCuerpoNuloLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.crear((ProductoInputDto) null));
    }

    @Test
    @DisplayName("CA-001-2 / RN-M01: actualizar valida línea y proveedor y nunca cambia el SKU")
    void actualizarConservaSkuYValidaDependencias() {
        LineaProducto linea = lineaRaiz();
        Producto existente = producto(linea);
        when(repositorio.findById(10L)).thenReturn(Optional.of(existente));
        when(lineaProductoRepository.findById(1L)).thenReturn(Optional.of(linea));

        var resultado = servicio.actualizar(10L,
                input("INTENTO-CAMBIAR", "Procesador nuevo", 1L));

        assertEquals("CMP-000001", resultado.sku());
        assertEquals("Procesador nuevo", resultado.descripcion());
        assertEquals(3L, resultado.proveedorPrincipalId());
        verify(auditoria).registrar(any(), any(), any(), eq(AccionAuditoria.MODIFICAR));
    }

    @Test
    @DisplayName("Actualizar con línea inexistente lanza EntityNotFoundException")
    void actualizarConLineaInexistenteLanza() {
        when(repositorio.findById(10L)).thenReturn(Optional.of(producto(lineaRaiz())));
        when(lineaProductoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> servicio.actualizar(10L, input(null, "Procesador", 99L)));
    }

    @Test
    @DisplayName("CA-001.1-1: Dar de baja desactiva el producto y registra auditoría")
    void darDeBajaDesactivaProducto() {
        Producto existente = producto(lineaRaiz());
        when(repositorio.findById(10L)).thenReturn(Optional.of(existente));

        servicio.bajaLogica(10L);

        assertFalse(existente.isActivo());
        verify(auditoria).registrar(any(), any(), any(), eq(AccionAuditoria.BAJA_LOGICA));
    }

    @Test
    @DisplayName("Obtener un producto inexistente lanza EntityNotFoundException")
    void obtenerProductoInexistenteLanza() {
        when(repositorio.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> servicio.obtenerPorId(404L));
    }

    @Test
    @DisplayName("Listar devuelve la página de productos")
    void listarDevuelvePagina() {
        when(repositorio.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(producto(lineaRaiz())),
                        PageRequest.of(0, 10), 1));

        var resultado = servicio.listar(0, 10);

        assertEquals(1, resultado.contenido().size());
        assertEquals("CMP-000001", resultado.contenido().get(0).sku());
    }

    @Test
    @DisplayName("CA-001-3: Crear con precio negativo lanza IllegalArgumentException")
    void crearConPrecioNegativoLanza() {
        when(lineaProductoRepository.findById(1L)).thenReturn(Optional.of(lineaRaiz()));

        ProductoInputDto dto = new ProductoInputDto("X-123", "Procesador", "pieza",
                new BigDecimal("-1.00"), new BigDecimal("16.00"), 1L, 3L, 10, 50, 5, null);

        assertThrows(IllegalArgumentException.class, () -> servicio.crear(dto));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("CA-001.2-1: Crear con umbral mínimo negativo lanza IllegalArgumentException")
    void crearConUmbralNegativoLanza() {
        when(lineaProductoRepository.findById(1L)).thenReturn(Optional.of(lineaRaiz()));

        ProductoInputDto dto = new ProductoInputDto("X-123", "Procesador", "pieza",
                new BigDecimal("3500.00"), new BigDecimal("16.00"), 1L, 3L, -1, 50, 5, null);

        assertThrows(IllegalArgumentException.class, () -> servicio.crear(dto));
        verify(repositorio, never()).save(any());
    }

    private static ProductoInputDto input(String sku, String descripcion, Long lineaId) {
        return new ProductoInputDto(sku, descripcion, "pieza", new BigDecimal("3500.00"),
                new BigDecimal("16.00"), lineaId, 3L, 10, 50, 5, "LEG-1");
    }

    private static LineaProducto lineaRaiz() {
        LineaProducto linea = new LineaProducto("COMP", "Componentes", 1, "CMP", null, null);
        asignarId(linea, 1L);
        return linea;
    }

    private static LineaProducto subLinea(LineaProducto padre) {
        LineaProducto linea = new LineaProducto("PROC", "Procesadores", 2, null, padre, null);
        asignarId(linea, 2L);
        return linea;
    }

    private static Producto producto(LineaProducto linea) {
        Producto producto = new Producto("CMP-000001", "Procesador original", "pieza",
                new BigDecimal("3500.00"), new BigDecimal("16.00"), linea, null,
                10, 50, 5, "LEG-1");
        asignarId(producto, 10L);
        return producto;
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
