package com.techsupply.erp.componentes.auditoria;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.techsupply.erp.comun.tipos.JsonCodec;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

class ServicioAuditoriaTest {

    @Table(name = "productos")
    private static class ProductoPrueba {
        @jakarta.persistence.Id
        private Long id = 77L;
    }

    @Test
    void guardaTablaRegistroIdAccionYJson() {
        RegistroAuditoriaPort port = mock(RegistroAuditoriaPort.class);
        JsonCodec json = mock(JsonCodec.class);
        org.mockito.Mockito.when(json.toJson("antes")).thenReturn("{\"sku\":\"A\"}");
        org.mockito.Mockito.when(json.toJson("despues")).thenReturn("{\"sku\":\"B\"}");
        ServicioAuditoria servicio = new ServicioAuditoria(port, json);
        ProductoPrueba producto = new ProductoPrueba();

        servicio.registrar(producto, "antes", "despues", AccionAuditoria.MODIFICAR);

        verify(port).guardar(eq("productos"), eq(77L), eq(AccionAuditoria.MODIFICAR),
                eq("{\"sku\":\"A\"}"), eq("{\"sku\":\"B\"}"));
    }

    @Test
    void permiteTablaEIdExplicitos() {
        RegistroAuditoriaPort port = mock(RegistroAuditoriaPort.class);
        JsonCodec json = mock(JsonCodec.class);
        ServicioAuditoria servicio = new ServicioAuditoria(port, json);

        servicio.registrar("usuarios", 9L, null, null, AccionAuditoria.LOGIN_EXITOSO);

        verify(port).guardar(eq("usuarios"), eq(9L), eq(AccionAuditoria.LOGIN_EXITOSO),
                eq(null), eq(null));
    }
}
