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
import com.techsupply.erp.maestra.api.ClienteInputDto;
import com.techsupply.erp.maestra.datos.ClienteRepository;
import com.techsupply.erp.maestra.dominio.Cliente;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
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

class ClienteServiceTest {

    private ClienteRepository repositorio;
    private ValidadorNegocio validador;
    private ServicioAuditoria auditoria;
    private ClienteService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(ClienteRepository.class);
        validador = mock(ValidadorNegocio.class);
        auditoria = mock(ServicioAuditoria.class);
        servicio = new ClienteService(repositorio, validador, auditoria);
        when(repositorio.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    @DisplayName("Crear cliente guarda los datos y registra auditoría CREAR")
    void crearGuardaYAudita() {
        var resultado = servicio.crear(input());

        assertEquals("Comercializadora del Golfo S.A.", resultado.nombre());
        assertEquals("CGO990101ABC", resultado.identificadorFiscal());
        assertEquals("compras@cgolf.com", resultado.correo());
        assertEquals(new BigDecimal("50000.00"), resultado.limiteCredito());
        assertEquals(30, resultado.plazoCreditoDias());
        assertTrue(resultado.activo());
        verify(validador).exigir(eq(true), eq("dto"), eq("El cuerpo es obligatorio"));
        verify(auditoria).registrar(any(), eq(null), any(), eq(AccionAuditoria.CREAR));
    }

    @Test
    @DisplayName("Crear o actualizar con cuerpo nulo lanza IllegalArgumentException")
    void crearConCuerpoNuloLanza() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.crear((ClienteInputDto) null));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.actualizar(1L, (ClienteInputDto) null));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("CA-003-1: Crear con nombre en blanco o límite negativo lanza IllegalArgumentException")
    void crearConDatosInvalidosLanza() {
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(
                new ClienteInputDto("  ", "RFC", null, null, null, null,
                        new BigDecimal("1000"), 30)));
        assertThrows(IllegalArgumentException.class, () -> servicio.crear(
                new ClienteInputDto("Cliente X", "RFC", null, null, null, null,
                        new BigDecimal("-1"), 30)));
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("Actualizar conserva el id, valida y registra auditoría MODIFICAR")
    void actualizarConservaIdValidaYAudita() {
        Cliente existente = cliente("Cliente anterior", new BigDecimal("10000.00"), 15);
        when(repositorio.findById(77L)).thenReturn(Optional.of(existente));

        var resultado = servicio.actualizar(77L, input());

        assertEquals(77L, resultado.id());
        assertEquals("Comercializadora del Golfo S.A.", resultado.nombre());
        assertEquals(new BigDecimal("50000.00"), resultado.limiteCredito());
        assertEquals(30, resultado.plazoCreditoDias());
        verify(validador).exigir(eq(true), eq("dto"), eq("El cuerpo es obligatorio"));
        verify(auditoria).registrar(any(), any(), any(), eq(AccionAuditoria.MODIFICAR));
    }

    @Test
    @DisplayName("Dar de baja desactiva el cliente y registra auditoría BAJA_LOGICA")
    void darDeBajaDesactivaCliente() {
        Cliente existente = cliente("Cliente Activo", new BigDecimal("10000.00"), 30);
        when(repositorio.findById(9L)).thenReturn(Optional.of(existente));

        servicio.bajaLogica(9L);

        assertFalse(existente.isActivo());
        verify(auditoria).registrar(any(), any(), any(), eq(AccionAuditoria.BAJA_LOGICA));
    }

    @Test
    @DisplayName("Obtener un cliente inexistente lanza EntityNotFoundException")
    void obtenerClienteInexistenteLanza() {
        when(repositorio.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> servicio.obtenerPorId(404L));
    }

    @Test
    @DisplayName("Buscar con filtro de texto usa Specification y devuelve coincidencias")
    void buscarConFiltroDevuelveCoincidencias() {
        FiltroBusqueda filtro = new FiltroBusqueda(0, 10, "nombre", Sort.Direction.ASC,
                Map.of("q", "Golfo"));
        when(repositorio.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(
                        cliente("Comercializadora del Golfo S.A.", new BigDecimal("50000.00"), 30)),
                        PageRequest.of(0, 10), 1));

        var resultado = servicio.buscar(filtro);

        assertEquals(1, resultado.contenido().size());
        assertEquals("Comercializadora del Golfo S.A.", resultado.contenido().get(0).nombre());
        verify(repositorio).findAll(any(Specification.class), any(Pageable.class));
    }

    private static ClienteInputDto input() {
        return new ClienteInputDto("Comercializadora del Golfo S.A.", "CGO990101ABC",
                "Laura Méndez", "272-100-2030", "compras@cgolf.com", "Blvd. Oriente 450",
                new BigDecimal("50000.00"), 30);
    }

    private static Cliente cliente(String nombre, BigDecimal limiteCredito, int plazoDias) {
        Cliente cliente = new Cliente(nombre, limiteCredito, plazoDias);
        asignarId(cliente, 77L);
        return cliente;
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
