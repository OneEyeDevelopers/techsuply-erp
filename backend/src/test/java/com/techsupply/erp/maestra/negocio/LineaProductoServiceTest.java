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
import com.techsupply.erp.maestra.api.LineaProductoInputDto;
import com.techsupply.erp.maestra.datos.DepartamentoRepository;
import com.techsupply.erp.maestra.datos.LineaProductoRepository;
import com.techsupply.erp.maestra.dominio.Departamento;
import com.techsupply.erp.maestra.dominio.LineaProducto;
import jakarta.persistence.EntityNotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LineaProductoServiceTest {

    private LineaProductoRepository repositorio;
    private DepartamentoRepository departamentoRepository;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private LineaProductoService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(LineaProductoRepository.class);
        departamentoRepository = mock(DepartamentoRepository.class);
        validador = mock(ValidadorNegocio.class);
        auditoria = mock(ServicioAuditoria.class);
        servicio = new LineaProductoService(repositorio, departamentoRepository,
                validador, auditoria);
        when(repositorio.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    @DisplayName("Crear línea de nivel 1 con prefijo de SKU guarda y audita")
    void crearLineaNivel1ConPrefijo() {
        var resultado = servicio.crear(
                new LineaProductoInputDto("COMP", "Componentes", 1, "CMP", null, null));

        assertEquals("COMP", resultado.codigo());
        assertEquals("Componentes", resultado.nombre());
        assertEquals(1, resultado.nivel());
        assertEquals("CMP", resultado.prefijoSku());
        assertTrue(resultado.activo());
        verify(auditoria).registrar(any(), eq(null), any(), eq(AccionAuditoria.CREAR));
    }

    @Test
    @DisplayName("Crear línea de nivel 1 sin prefijo de SKU lanza IllegalArgumentException")
    void crearLineaNivel1SinPrefijoLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(
                new LineaProductoInputDto("COMP", "Componentes", 1, null, null, null)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("Crear subfamilia de nivel 2 con padre válida")
    void crearSubfamiliaNivel2ConPadre() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(lineaRaiz()));

        var resultado = servicio.crear(
                new LineaProductoInputDto("PROC", "Procesadores", 2, null, 1L, null));

        assertEquals(2, resultado.nivel());
        assertEquals(1L, resultado.lineaPadreId());
        verify(repositorio).findById(1L);
    }

    @Test
    @DisplayName("Crear línea de nivel 2 con prefijo propio lanza IllegalArgumentException")
    void crearLineaNivel2ConPrefijoPropioLanza() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(lineaRaiz()));

        assertThrows(IllegalArgumentException.class, () -> servicio.crear(
                new LineaProductoInputDto("PROC", "Procesadores", 2, "XX", 1L, null)));
    }

    @Test
    @DisplayName("Crear con nivel fuera del rango 1-3 lanza IllegalArgumentException")
    void crearConNivelFueraDeRangoLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(
                new LineaProductoInputDto("COMP", "Componentes", 4, "CMP", null, null)));
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(
                new LineaProductoInputDto("COMP", "Componentes", 0, "CMP", null, null)));
    }

    @Test
    @DisplayName("Crear o actualizar con cuerpo nulo lanza IllegalArgumentException")
    void crearConCuerpoNuloLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.crear((LineaProductoInputDto) null));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.actualizar(1L, (LineaProductoInputDto) null));
    }

    @Test
    @DisplayName("Actualizar resuelve departamento y registra auditoría MODIFICAR")
    void actualizarResuelveDepartamentoYAudita() {
        LineaProducto existente = lineaRaiz();
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        Departamento departamento = departamento();
        when(departamentoRepository.findById(4L)).thenReturn(Optional.of(departamento));

        var resultado = servicio.actualizar(1L,
                new LineaProductoInputDto("COMP", "Componentes nuevos", 1, "CMP", null, 4L));

        assertEquals(1L, resultado.id());
        assertEquals("Componentes nuevos", resultado.nombre());
        assertEquals(4L, resultado.departamentoId());
        verify(auditoria).registrar(any(), any(), any(), eq(AccionAuditoria.MODIFICAR));
    }

    @Test
    @DisplayName("Actualizar con departamento inexistente lanza EntityNotFoundException")
    void actualizarConDepartamentoInexistenteLanza() {
        when(repositorio.findById(1L)).thenReturn(Optional.of(lineaRaiz()));
        when(departamentoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> servicio.actualizar(1L,
                new LineaProductoInputDto("COMP", "Componentes", 1, "CMP", null, 99L)));
    }

    @Test
    @DisplayName("Dar de baja desactiva la línea y registra auditoría BAJA_LOGICA")
    void darDeBajaDesactivaLinea() {
        LineaProducto existente = lineaRaiz();
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));

        servicio.bajaLogica(1L);

        assertFalse(existente.isActivo());
        verify(auditoria).registrar(any(), any(), any(), eq(AccionAuditoria.BAJA_LOGICA));
    }

    private static LineaProducto lineaRaiz() {
        LineaProducto linea = new LineaProducto("COMP", "Componentes", 1, "CMP", null, null);
        asignarId(linea, 1L);
        return linea;
    }

    private static Departamento departamento() {
        Departamento departamento = new Departamento("DEP-COM", "Comercial");
        asignarId(departamento, 4L);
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
