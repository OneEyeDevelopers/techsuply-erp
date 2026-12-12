package com.techsupply.erp.ventas.negocio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.maestra.api.ClienteDto;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorCreditoTest {

    private final ValidadorCredito validador = new ValidadorCredito();

    @Test
    @DisplayName("CA-025-2: Calcula el crédito disponible descontando comprometido y facturado")
    void calculaCreditoDisponible() {
        var estado = validador.calcularEstadoCredito(
                clienteActivo(new BigDecimal("10000.00")),
                new BigDecimal("2500.00"),
                new BigDecimal("1500.00"));

        assertEquals(new BigDecimal("10000.00"), estado.limiteCredito());
        assertEquals(new BigDecimal("2500.00"), estado.saldoComprometido());
        assertEquals(new BigDecimal("1500.00"), estado.saldoFacturado());
        assertEquals(new BigDecimal("4000.00"), estado.saldoTotalUtilizado());
        assertEquals(new BigDecimal("6000.00"), estado.creditoDisponible());
    }

    @Test
    @DisplayName("Caso límite exacto: aprueba cuando el monto es igual al crédito disponible")
    void apruebaMontoExactoAlDisponible() {
        assertDoesNotThrow(() -> validador.validar(
                clienteActivo(new BigDecimal("5000.00")),
                new BigDecimal("2000.00"),
                new BigDecimal("1000.00"),
                new BigDecimal("2000.00")));
    }

    @Test
    @DisplayName("CA-025-1: Caso límite excedido: rechaza cuando el monto supera por un centavo el disponible")
    void rechazaMontoExcedido() {
        assertThrows(ExcepcionValidacion.class, () -> validador.validar(
                clienteActivo(new BigDecimal("5000.00")),
                new BigDecimal("2000.00"),
                new BigDecimal("1000.00"),
                new BigDecimal("2000.01")));
    }

    @Test
    @DisplayName("Caso cliente inactivo: rechaza aunque tenga límite de crédito suficiente")
    void rechazaClienteInactivo() {
        ClienteDto inactivo = new ClienteDto(10L, "Cliente Inactivo", "RFC", "Contacto",
                "555", "a@b.com", "Dir", new BigDecimal("50000.00"), 30, false);

        assertThrows(ExcepcionValidacion.class, () -> validador.validar(
                inactivo,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new BigDecimal("100.00")));
    }

    @Test
    @DisplayName("Rechaza cliente nulo o monto negativo")
    void rechazaParametrosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> validador.calcularEstadoCredito(null, BigDecimal.ZERO, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> validador.validar(clienteActivo(BigDecimal.TEN), BigDecimal.ZERO,
                        BigDecimal.ZERO, new BigDecimal("-0.01")));
    }

    private static ClienteDto clienteActivo(BigDecimal limite) {
        return new ClienteDto(10L, "Cliente Demo", "CDM010101AAA", "Ana",
                "555-0000", "ana@demo.com", "Centro 1", limite, 30, true);
    }
}
