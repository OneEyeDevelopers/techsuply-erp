package com.techsupply.erp.maestra.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.maestra.api.ProveedorInputDto;
import com.techsupply.erp.maestra.datos.ProveedorRepository;
import com.techsupply.erp.maestra.dominio.Proveedor;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ProveedorServiceTest {

    @Test
    void actualizarConservaIdValidaYAudita() {
        ProveedorRepository repo = mock(ProveedorRepository.class);
        ValidadorNegocio validador = mock(ValidadorNegocio.class);
        ServicioAuditoria auditoria = mock(ServicioAuditoria.class);
        Proveedor existente = new Proveedor("Proveedor anterior", 30);
        java.lang.reflect.Field idField;
        try {
            idField = Proveedor.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(existente, 77L);
        } catch (ReflectiveOperationException exception) {
            throw new RuntimeException(exception);
        }
        when(repo.findById(77L)).thenReturn(Optional.of(existente));
        when(repo.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        ProveedorService servicio = new ProveedorService(repo, validador, auditoria);

        var resultado = servicio.actualizar(77L,
                new ProveedorInputDto("Proveedor nuevo", "RFC", "Contacto",
                        "555", "correo@test.com", "Dirección", 45));

        assertEquals(77L, resultado.id());
        assertEquals("Proveedor nuevo", resultado.nombre());
        verify(validador).exigir(eq(true), eq("dto"), eq("El cuerpo es obligatorio"));
        verify(auditoria).registrar(any(), any(), any(), any());
    }
}
