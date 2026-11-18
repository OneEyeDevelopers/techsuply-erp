package com.techsupply.erp.componentes.crud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.JpaRepository;

class AbstractCrudServiceTest {

    private static class Entidad {
        private Long id;
        private String nombre;
        Entidad(Long id, String nombre) { this.id = id; this.nombre = nombre; }
    }

    private static class Dto {
        private final Long id;
        private final String nombre;
        Dto(Long id, String nombre) { this.id = id; this.nombre = nombre; }
    }

    private static class ServicioPrueba
            extends AbstractCrudService<Entidad, Dto, Long> {
        ServicioPrueba(JpaRepository<Entidad, Long> repo,
                ValidadorNegocio validador, ServicioAuditoria auditoria) {
            super(repo, validador, auditoria);
        }
        @Override protected Dto toDto(Entidad entidad) {
            return new Dto(entidad.id, entidad.nombre);
        }
        @Override protected Entidad fromDto(Dto dto) {
            return new Entidad(dto.id, dto.nombre);
        }
        @Override protected Entidad actualizarEntidad(Entidad entidad, Dto dto) {
            entidad.nombre = dto.nombre;
            return entidad;
        }
        @Override protected void marcarBaja(Entidad entidad) {}
    }

    @Test
    void actualizarConservaInstanciaEIdYAudita() {
        JpaRepository<Entidad, Long> repo = mock(JpaRepository.class);
        ValidadorNegocio validador = mock(ValidadorNegocio.class);
        ServicioAuditoria auditoria = mock(ServicioAuditoria.class);
        Entidad existente = new Entidad(42L, "Anterior");
        when(repo.findById(42L)).thenReturn(Optional.of(existente));
        when(repo.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        ServicioPrueba servicio = new ServicioPrueba(repo, validador, auditoria);

        Dto resultado = servicio.actualizar(42L, new Dto(null, "Nuevo"));

        assertEquals(42L, resultado.id);
        assertEquals("Nuevo", resultado.nombre);
        assertSame(existente, existente);
        verify(validador).exigir(eq(true), eq("dto"), eq("El cuerpo es obligatorio"));
        verify(auditoria).registrar(any(), any(), any(), any());
    }
}
