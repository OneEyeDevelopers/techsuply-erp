package com.techsupply.erp.ventas.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.ventas.datos.FacturaRepository;
import com.techsupply.erp.ventas.datos.OrdenVentaRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CreditoClienteServiceTest {

    private GestionMaestraApi gestionMaestraApi;
    private OrdenVentaRepository ordenVentaRepository;
    private FacturaRepository facturaRepository;
    private CreditoClienteService servicio;

    @BeforeEach
    void preparar() {
        gestionMaestraApi = mock(GestionMaestraApi.class);
        ordenVentaRepository = mock(OrdenVentaRepository.class);
        facturaRepository = mock(FacturaRepository.class);
        servicio = new CreditoClienteService(gestionMaestraApi, ordenVentaRepository, facturaRepository);
    }

    @Test
    @DisplayName("Consulta el crédito disponible combinando cliente y saldos de repositorios")
    void consultaCreditoDisponible() {
        when(gestionMaestraApi.consultarCliente(10L)).thenReturn(
                new ClienteDto(10L, "Cliente Demo", "RFC", "Ana", "555", "a@b.com",
                        "Dir", new BigDecimal("8000.00"), 30, true));
        when(ordenVentaRepository.sumarTotalPorClienteYEstados(eq(10L), anyCollection()))
                .thenReturn(new BigDecimal("1200.00"));
        when(facturaRepository.sumarSaldoPendientePorCliente(10L))
                .thenReturn(new BigDecimal("800.00"));

        var dto = servicio.consultarCreditoDisponible(10L);

        assertEquals(new BigDecimal("6000.00"), dto.creditoDisponible());
    }

    @Test
    @DisplayName("Valida crédito para monto delegando en el validador puro")
    void validaCreditoParaMonto() {
        when(gestionMaestraApi.consultarCliente(10L)).thenReturn(
                new ClienteDto(10L, "Cliente Demo", "RFC", "Ana", "555", "a@b.com",
                        "Dir", new BigDecimal("5000.00"), 30, true));
        when(ordenVentaRepository.sumarTotalPorClienteYEstados(eq(10L), anyCollection()))
                .thenReturn(new BigDecimal("2000.00"));
        when(facturaRepository.sumarSaldoPendientePorCliente(10L))
                .thenReturn(BigDecimal.ZERO);

        servicio.validarCreditoParaMonto(10L, new BigDecimal("3000.00"));
        assertThrows(IllegalArgumentException.class, () -> servicio.consultarCreditoDisponible(null));
    }
}
