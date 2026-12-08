package com.techsupply.erp.ventas.negocio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.ventas.datos.FacturaRepository;
import com.techsupply.erp.ventas.datos.OrdenVentaRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidadorCreditoTest {

    private GestionMaestraApi gestionMaestraApi;
    private OrdenVentaRepository ordenVentaRepository;
    private FacturaRepository facturaRepository;
    private ValidadorCredito validadorCredito;

    @BeforeEach
    void preparar() {
        gestionMaestraApi = mock(GestionMaestraApi.class);
        ordenVentaRepository = mock(OrdenVentaRepository.class);
        facturaRepository = mock(FacturaRepository.class);
        validadorCredito = new ValidadorCredito(
                gestionMaestraApi, ordenVentaRepository, facturaRepository);
    }

    @Test
    @DisplayName("Calcula correctamente el crédito disponible sumando comprometido y facturado")
    void calculaCreditoDisponibleCorrectamente() {
        when(gestionMaestraApi.consultarCliente(10L)).thenReturn(clienteActivo(new BigDecimal("10000.00")));
        when(ordenVentaRepository.sumarTotalPorClienteYEstados(eq(10L), anyCollection()))
                .thenReturn(new BigDecimal("2500.00"));
        when(facturaRepository.sumarSaldoPendientePorCliente(10L))
                .thenReturn(new BigDecimal("1500.00"));

        var resultado = validadorCredito.consultarCreditoDisponible(10L);

        assertEquals(new BigDecimal("10000.00"), resultado.limiteCredito());
        assertEquals(new BigDecimal("2500.00"), resultado.saldoComprometido());
        assertEquals(new BigDecimal("1500.00"), resultado.saldoFacturado());
        assertEquals(new BigDecimal("4000.00"), resultado.saldoTotalUtilizado());
        assertEquals(new BigDecimal("6000.00"), resultado.creditoDisponible());
    }

    @Test
    @DisplayName("Aprueba operación cuando el monto es exactamente igual al crédito disponible")
    void apruebaMontoExactoAlDisponible() {
        when(gestionMaestraApi.consultarCliente(10L)).thenReturn(clienteActivo(new BigDecimal("5000.00")));
        when(ordenVentaRepository.sumarTotalPorClienteYEstados(eq(10L), anyCollection()))
                .thenReturn(new BigDecimal("2000.00"));
        when(facturaRepository.sumarSaldoPendientePorCliente(10L))
                .thenReturn(new BigDecimal("1000.00"));

        assertDoesNotThrow(() ->
                validadorCredito.validarCreditoParaMonto(10L, new BigDecimal("2000.00")));
    }

    @Test
    @DisplayName("Rechaza operación cuando el monto excede por un centavo el crédito disponible")
    void rechazaMontoExcedido() {
        when(gestionMaestraApi.consultarCliente(10L)).thenReturn(clienteActivo(new BigDecimal("5000.00")));
        when(ordenVentaRepository.sumarTotalPorClienteYEstados(eq(10L), anyCollection()))
                .thenReturn(new BigDecimal("2000.00"));
        when(facturaRepository.sumarSaldoPendientePorCliente(10L))
                .thenReturn(new BigDecimal("1000.00"));

        assertThrows(ExcepcionValidacion.class, () ->
                validadorCredito.validarCreditoParaMonto(10L, new BigDecimal("2000.01")));
    }

    @Test
    @DisplayName("Rechaza operación si el cliente está inactivo aunque tenga límite suficiente")
    void rechazaClienteInactivo() {
        ClienteDto inactivo = new ClienteDto(10L, "Cliente Inactivo", "RFC", "Contacto",
                "555", "a@b.com", "Dir", new BigDecimal("50000.00"), 30, false);
        when(gestionMaestraApi.consultarCliente(10L)).thenReturn(inactivo);
        when(ordenVentaRepository.sumarTotalPorClienteYEstados(eq(10L), anyCollection()))
                .thenReturn(BigDecimal.ZERO);
        when(facturaRepository.sumarSaldoPendientePorCliente(10L))
                .thenReturn(BigDecimal.ZERO);

        assertThrows(ExcepcionValidacion.class, () ->
                validadorCredito.validarCreditoParaMonto(10L, new BigDecimal("100.00")));
    }

    @Test
    @DisplayName("Rechaza parámetros nulos o negativos")
    void rechazaParametrosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> validadorCredito.consultarCreditoDisponible(null));
        assertThrows(IllegalArgumentException.class,
                () -> validadorCredito.validarCreditoParaMonto(10L, null));
        assertThrows(IllegalArgumentException.class,
                () -> validadorCredito.validarCreditoParaMonto(10L, new BigDecimal("-10.00")));
    }

    private static ClienteDto clienteActivo(BigDecimal limite) {
        return new ClienteDto(10L, "Cliente Demo", "CDM010101AAA", "Ana",
                "555-0000", "ana@demo.com", "Centro 1", limite, 30, true);
    }
}
