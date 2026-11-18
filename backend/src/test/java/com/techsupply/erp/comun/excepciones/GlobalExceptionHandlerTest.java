package com.techsupply.erp.comun.excepciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final HttpServletRequest request = mock(HttpServletRequest.class);

    @Test
    void responde400ParaArgumentoInvalido() {
        when(request.getRequestURI()).thenReturn("/api/v1/prueba");
        var respuesta = handler.handleIllegalArgument(
                new IllegalArgumentException("Dato inválido"), request);
        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
    }

    @Test
    void responde404ParaEntidadNoEncontrada() {
        when(request.getRequestURI()).thenReturn("/api/v1/prueba/99");
        var respuesta = handler.handleNotFound(
                new EntityNotFoundException("No existe"), request);
        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());

        respuesta = handler.handleNotFound(new NoSuchElementException("No existe"), request);
        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
    }

    @Test
    void responde409ParaConflicto() {
        when(request.getRequestURI()).thenReturn("/api/v1/prueba");
        var respuesta = handler.handleConflict(
                new DataIntegrityViolationException("Duplicado"), request);
        assertEquals(HttpStatus.CONFLICT, respuesta.getStatusCode());
    }

    @Test
    void responde403ParaAccesoDenegado() {
        when(request.getRequestURI()).thenReturn("/api/v1/protegida");
        var respuesta = handler.handleAccessDenied(
                new AccessDeniedException("denegado"), request);
        assertEquals(HttpStatus.FORBIDDEN, respuesta.getStatusCode());
    }
}
