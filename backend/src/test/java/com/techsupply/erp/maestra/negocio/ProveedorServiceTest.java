package com.techsupply.erp.maestra.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.maestra.api.ProveedorInputDto;
import com.techsupply.erp.maestra.datos.ProveedorRepository;
import com.techsupply.erp.maestra.dominio.Proveedor;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

class ProveedorServiceTest {

    private ProveedorRepository repositorio;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private ProveedorService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(ProveedorRepository.class);
        validador = mock(ValidadorNegocio.class);
        auditoria = mock(ServicioAuditoria.class);
        servicio = new ProveedorService(repositorio, validador, auditoria);
        when(repositorio.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    @DisplayName("CA-002-1: Crear proveedor con datos obligatorios guarda y registra auditoría")
    void crearGuardaYAudita() {
        var resultado = servicio.crear(input());

        assertEquals("TechImport S.A.", resultado.nombre());
        assertEquals("TIMP010101A1", resultado.identificadorFiscal());
        assertEquals("ventas@techimport.com", resultado.correo());
        assertEquals(45, resultado.diasCredito());
        assertTrue(resultado.activo());
        verify(validador).exigir(eq(true), eq("dto"), eq("El cuerpo es obligatorio"));
        verify(auditoria).registrar(any(), eq(null), any(), eq(AccionAuditoria.CREAR));
    }

    @Test
    @DisplayName("Crear o actualizar con cuerpo nulo lanza IllegalArgumentException")
    void crearConCuerpoNuloLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.crear((ProveedorInputDto) null));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.actualizar(1L, (ProveedorInputDto) null));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("Crear con nombre en blanco lanza IllegalArgumentException")
    void crearConNombreEnBlancoLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(
                new ProveedorInputDto("  ", "RFC", null, null, null, null, 30)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("Actualizar conserva el id, valida y registra auditoría MODIFICAR")
    void actualizarConservaIdValidaYAudita() {
        Proveedor existente = proveedor("Proveedor anterior", 30);
        when(repositorio.findById(77L)).thenReturn(Optional.of(existente));

        var resultado = servicio.actualizar(77L, input());

        assertEquals(77L, resultado.id());
        assertEquals("TechImport S.A.", resultado.nombre());
        assertEquals(45, resultado.diasCredito());
        verify(validador).exigir(eq(true), eq("dto"), eq("El cuerpo es obligatorio"));
        verify(auditoria).registrar(any(), any(), any(), eq(AccionAuditoria.MODIFICAR));
    }

    @Test
    @DisplayName("Dar de baja desactiva el proveedor y registra auditoría BAJA_LOGICA")
    void darDeBajaDesactivaProveedor() {
        Proveedor existente = proveedor("TechImport", 30);
        when(repositorio.findById(9L)).thenReturn(Optional.of(existente));

        servicio.bajaLogica(9L);

        assertFalse(existente.isActivo());
        verify(auditoria).registrar(any(), any(), any(), eq(AccionAuditoria.BAJA_LOGICA));
    }

    @Test
    @DisplayName("Obtener un proveedor inexistente lanza EntityNotFoundException")
    void obtenerProveedorInexistenteLanza() {
        when(repositorio.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> servicio.obtenerPorId(404L));
    }

    @Test
    @DisplayName("Listar devuelve la página de proveedores")
    void listarDevuelvePagina() {
        when(repositorio.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(proveedor("TechImport", 30)),
                        PageRequest.of(0, 10), 1));

        var resultado = servicio.listar(0, 10);

        assertEquals(1, resultado.contenido().size());
        assertEquals("TechImport", resultado.contenido().get(0).nombre());
    }

    @Test
    @DisplayName("Buscar con filtro de texto usa Specification y devuelve coincidencias")
    void buscarConFiltroDevuelveCoincidencias() {
        FiltroBusqueda filtro = new FiltroBusqueda(0, 10, "nombre", Sort.Direction.ASC,
                Map.of("q", "Tech"));
        when(repositorio.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(proveedor("TechImport", 30)),
                        PageRequest.of(0, 10), 1));

        var resultado = servicio.buscar(filtro);

        assertEquals(1, resultado.contenido().size());
        assertEquals("TechImport", resultado.contenido().get(0).nombre());
        verify(repositorio).findAll(any(Specification.class), any(Pageable.class));
    }

    private static ProveedorInputDto input() {
        return new ProveedorInputDto("TechImport S.A.", "TIMP010101A1", "Ventas",
                "555-1001", "ventas@techimport.com", "Av. Industrial 123", 45);
    }

    private static Proveedor proveedor(String nombre, int diasCredito) {
        Proveedor proveedor = new Proveedor(nombre, diasCredito);
        asignarId(proveedor, 77L);
        return proveedor;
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
