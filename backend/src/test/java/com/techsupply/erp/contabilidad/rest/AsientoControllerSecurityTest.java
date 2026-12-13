package com.techsupply.erp.contabilidad.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.techsupply.erp.contabilidad.api.AsientoManualInputDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class AsientoControllerSecurityTest {

    @Test
    @DisplayName("CA-029.1-2 / CA-044-1: Registro de asiento manual restringido exclusivamente a ADMIN y FINANZAS")
    void asientoManualExigeRolFinanzasOAdmin() throws NoSuchMethodException {
        var metodo = AsientoController.class.getMethod("registrarManual", AsientoManualInputDto.class);
        PreAuthorize anotacion = metodo.getAnnotation(PreAuthorize.class);
        assertNotNull(anotacion);
        assertEquals("hasAnyRole('ADMIN','FINANZAS')", anotacion.value());
    }
}
