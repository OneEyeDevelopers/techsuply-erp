package com.techsupply.erp.comun.excepciones;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.validation.ConstraintViolationException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(),
                        error.getDefaultMessage() == null ? "Valor inválido" : error.getDefaultMessage()));
        return validationResponse(request, exception.getMessage(), errores);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBinding(
            BindException exception,
            HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(),
                        error.getDefaultMessage() == null ? "Valor inválido" : error.getDefaultMessage()));
        return validationResponse(request, exception.getMessage(), errores);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        exception.getConstraintViolations().forEach(violation ->
                errores.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage()));
        return validationResponse(request, exception.getMessage(), errores);
    }

    @ExceptionHandler(ExcepcionValidacion.class)
    public ResponseEntity<ErrorResponse> handleBusinessValidation(
            ExcepcionValidacion exception, HttpServletRequest request) {
        return validationResponse(request, exception.getMessage(), exception.getErroresPorCampo());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(
            Exception exception,
            HttpServletRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ErrorResponse response = new ErrorResponse(
                Instant.now(), status.value(), status.getReasonPhrase(),
                exception.getMessage(), request.getRequestURI(), Map.of());
        return ResponseEntity.status(status).body(response);
    }

    private ResponseEntity<ErrorResponse> validationResponse(
            HttpServletRequest request, String message, Map<String, String> errores) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(new ErrorResponse(
                Instant.now(), status.value(), status.getReasonPhrase(),
                message, request.getRequestURI(), Map.copyOf(errores)));
    }
}
