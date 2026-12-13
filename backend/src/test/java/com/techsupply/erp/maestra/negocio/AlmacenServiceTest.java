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
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.maestra.api.AlmacenInputDto;
import com.techsupply.erp.maestra.datos.AlmacenRepository;
import com.techsupply.erp.maestra.dominio.Almacen;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class AlmacenServiceTest {

    private AlmacenRepository repositorio;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private AlmacenService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(AlmacenRepository.class);
        validador = mock(ValidadorNegocio.class);
        auditoria = mock(ServicioAuditoria.class);
        servicio = new AlmacenService(repositorio, validador, auditoria);
        when(repositorio.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    @DisplayName("CA-005-1: Crear almacén con código único guarda los datos y audita")
    void crearAlmacenGuardaYAudita() {
        var resultado = servicio.crear(input());

        assertEquals("ALM-CEN", resultado.codigo());
        assertEquals("Almacén Central", resultado.nombre());
        assertEquals("Zona Norte", resultado.ubicacion());
        assertEquals(1000, resultado.capacidad());
        assertTrue(resultado.activo());
        verify(auditoria).registrar(any(), eq(null), any(), eq(AccionAuditoria.CREAR));
    }

    @Test
    @DisplayName("Crear con capacidad no positiva lanza IllegalArgumentException")
    void crearConCapacidadNoPositivaLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(
                new AlmacenInputDto("ALM-X", "Almacén X", null, 0)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("Crear o actualizar con cuerpo nulo lanza IllegalArgumentException")
    void crearConCuerpoNuloLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.crear((AlmacenInputDto) null));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.actualizar(1L, (AlmacenInputDto) null));
    }

    @Test
    @DisplayName("Actualizar cambia los datos y registra auditoría MODIFICAR")
    void actualizarCambiaDatosYAudita() {
        Almacen existente = almacen();
        when(repositorio.findById(5L)).thenReturn(Optional.of(existente));

        var resultado = servicio.actualizar(5L,
                new AlmacenInputDto("ALM-NOR", "Almacén Norte", "Sur", 500));

        assertEquals(5L, resultado.id());
        assertEquals("ALM-NOR", resultado.codigo());
        assertEquals("Sur", resultado.ubicacion());
        assertEquals(500, resultado.capacidad());
        verify(auditoria).registrar(any(), any(), any(), eq(AccionAuditoria.MODIFICAR));
    }

    @Test
    @DisplayName("Dar de baja desactiva el almacén y registra auditoría BAJA_LOGICA")
    void darDeBajaDesactivaAlmacen() {
        Almacen existente = almacen();
        when(repositorio.findById(5L)).thenReturn(Optional.of(existente));

        servicio.bajaLogica(5L);

        assertFalse(existente.isActivo());
        verify(auditoria).registrar(any(), any(), any(), eq(AccionAuditoria.BAJA_LOGICA));
    }

    @Test
    @DisplayName("Obtener un almacén inexistente lanza EntityNotFoundException")
    void obtenerAlmacenInexistenteLanza() {
        when(repositorio.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> servicio.obtenerPorId(404L));
    }

    @Test
    @DisplayName("Listar devuelve la página de almacenes")
    void listarDevuelvePagina() {
        when(repositorio.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(almacen()), PageRequest.of(0, 10), 1));

        var resultado = servicio.listar(0, 10);

        assertEquals(1, resultado.contenido().size());
        assertEquals("ALM-CEN", resultado.contenido().get(0).codigo());
    }

    private static AlmacenInputDto input() {
        return new AlmacenInputDto("ALM-CEN", "Almacén Central", "Zona Norte", 1000);
    }

    private static Almacen almacen() {
        Almacen almacen = new Almacen("ALM-CEN", "Almacén Central", 1000);
        asignarId(almacen, 5L);
        return almacen;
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
