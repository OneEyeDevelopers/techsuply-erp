package com.techsupply.erp.reporteria.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.inventario.api.AnalisisAbcDto;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.reporteria.datos.AnalisisFinancieroRepository;
import com.techsupply.erp.reporteria.datos.AnalisisFinancieroRepository.FilaCliente;
import com.techsupply.erp.reporteria.datos.AnalisisFinancieroRepository.TotalesOperativos;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AnalisisFinancieroServiceTest {

    private AnalisisFinancieroRepository repository;
    private InventarioApi inventarioApi;
    private AnalisisFinancieroService service;

    @BeforeEach
    void preparar() {
        repository = mock(AnalisisFinancieroRepository.class);
        inventarioApi = mock(InventarioApi.class);
        service = new AnalisisFinancieroService(repository, inventarioApi, new ValidadorNegocio());
    }

    @Test
    @DisplayName("RF-041: Calcula rentabilidad y margen bruto por cliente ordenado descendente")
    void calculaRentabilidadPorCliente() {
        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);

        when(repository.consultarRentabilidadClientes(desde, hasta)).thenReturn(List.of(
                new FilaCliente(1L, "Cliente Alpha", 3L, new BigDecimal("50000.00"), new BigDecimal("35000.00")),
                new FilaCliente(2L, "Cliente Beta", 5L, new BigDecimal("80000.00"), new BigDecimal("50000.00"))));

        var resultado = service.rentabilidadPorCliente(desde, hasta);

        assertEquals(2, resultado.size());
        // Cliente Beta primero por mayor utilidad bruta (30,000 vs 15,000)
        assertEquals("Cliente Beta", resultado.get(0).cliente());
        assertEquals(new BigDecimal("30000.00"), resultado.get(0).utilidadBruta());
        assertEquals(new BigDecimal("37.50"), resultado.get(0).margenPorcentaje());

        assertEquals("Cliente Alpha", resultado.get(1).cliente());
        assertEquals(new BigDecimal("15000.00"), resultado.get(1).utilidadBruta());
        assertEquals(new BigDecimal("30.00"), resultado.get(1).margenPorcentaje());
    }

    @Test
    @DisplayName("RF-042 / CA-042-1: Calcula utilidad operativa de 20,000.00 y margen operativo de 20.00%")
    void calculaMargenOperativoVeinteMilYVeintePorCiento() {
        LocalDate desde = LocalDate.of(2026, 12, 1);
        LocalDate hasta = LocalDate.of(2026, 12, 31);

        when(repository.consultarTotalesOperativos(desde, hasta)).thenReturn(
                new TotalesOperativos(
                        new BigDecimal("100000.00"),
                        new BigDecimal("65000.00"),
                        new BigDecimal("15000.00")));

        var margen = service.margenOperativo(desde, hasta);

        assertEquals(new BigDecimal("35000.00"), margen.utilidadBruta());
        assertEquals(new BigDecimal("20000.00"), margen.utilidadOperativa());
        assertEquals(new BigDecimal("20.00"), margen.margenOperativoPct());
    }

    @Test
    @DisplayName("RF-043 / CA-043-1: Reutiliza analisisAbc de Inventario y expone umbral 15% y conteo por clase")
    void reutilizaAnalisisAbcDeInventario() {
        when(inventarioApi.analisisAbc()).thenReturn(List.of(
                new AnalisisAbcDto(1L, "SKU-1", "Servidor", new BigDecimal("80000.00"), new BigDecimal("80.00"), "A"),
                new AnalisisAbcDto(2L, "SKU-2", "Switch", new BigDecimal("15000.00"), new BigDecimal("95.00"), "B"),
                new AnalisisAbcDto(3L, "SKU-3", "Cable UTP", new BigDecimal("5000.00"), new BigDecimal("100.00"), "C")));

        var abc = service.reporteAbc();

        verify(inventarioApi).analisisAbc();
        assertEquals(new BigDecimal("100000.00"), abc.consumoTotal());
        assertEquals(new BigDecimal("15.00"), abc.umbralParticipacionPct());
        assertEquals(3, abc.totalProductos());
        assertEquals(1L, abc.productosClaseA());
        assertEquals(1L, abc.productosClaseB());
        assertEquals(1L, abc.productosClaseC());
    }
}
