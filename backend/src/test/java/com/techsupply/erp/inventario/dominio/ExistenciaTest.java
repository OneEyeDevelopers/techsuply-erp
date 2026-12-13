package com.techsupply.erp.inventario.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ExistenciaTest {

    @Test
    @DisplayName("CA-014.2-1: Disponibilidad resta las unidades reservadas (40 - 15 = 25)")
    void disponibilidadRestaLasUnidadesReservadas() {
        Existencia existencia = new Existencia(1L, 2L, 40, BigDecimal.valueOf(12));

        existencia.reservar(15);

        assertEquals(25, existencia.disponible());
    }

    @Test
    @DisplayName("CA-014.2-2: Reserva rechazada cuando supera la disponibilidad")
    void reservaNoPuedeSuperarLaDisponibilidad() {
        Existencia existencia = new Existencia(1L, 2L, 5, BigDecimal.TEN);

        assertThrows(IllegalArgumentException.class, () -> existencia.reservar(6));
        assertEquals(5, existencia.getCantidadFisica());
        assertEquals(0, existencia.getCantidadReservada());
    }

    @Test
    @DisplayName("CA-014-2: Salida rechazada cuando supera disponibilidad libre")
    void salidaNoPuedeConsumirUnidadesReservadas() {
        Existencia existencia = new Existencia(1L, 2L, 10, BigDecimal.TEN);
        existencia.reservar(7);

        assertThrows(IllegalArgumentException.class, () -> existencia.registrarSalida(4));
        assertEquals(10, existencia.getCantidadFisica());
        assertEquals(7, existencia.getCantidadReservada());
    }

    @Test
    @DisplayName("CA-029.3-1: Entrada calcula costo promedio ponderado (10 a 100 + 10 a 120 = 110)")
    void entradaCalculaElCostoPromedioPonderado() {
        Existencia existencia = new Existencia(1L, 2L, 10, BigDecimal.TEN);

        existencia.registrarEntrada(10, BigDecimal.valueOf(20));
        assertEquals(20, existencia.getCantidadFisica());
        assertEquals(0, existencia.getCantidadReservada());
        assertEquals(15, existencia.getCostoPromedio().doubleValue(), 0.0001);

        Existencia cpp = new Existencia(1L, 3L, 10, new BigDecimal("100.00"));
        cpp.registrarEntrada(10, new BigDecimal("120.00"));
        assertEquals(20, cpp.getCantidadFisica());
        assertEquals(0, cpp.getCostoPromedio().compareTo(new BigDecimal("110.00")));
    }

    @Test
    void cantidadesDeMovimientoDebenSerPositivas() {
        Existencia existencia = new Existencia(1L, 2L, 10, BigDecimal.TEN);

        assertThrows(IllegalArgumentException.class,
                () -> existencia.registrarEntrada(0, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> existencia.registrarSalida(-1));
    }
}
