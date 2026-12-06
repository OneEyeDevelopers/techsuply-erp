package com.techsupply.erp.inventario.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ExistenciaTest {

    @Test
    void disponibilidadRestaLasUnidadesReservadas() {
        Existencia existencia = new Existencia(1L, 2L, 40, BigDecimal.valueOf(12));

        existencia.reservar(15);

        assertEquals(25, existencia.disponible());
    }

    @Test
    void reservaNoPuedeSuperarLaDisponibilidad() {
        Existencia existencia = new Existencia(1L, 2L, 5, BigDecimal.TEN);

        assertThrows(IllegalArgumentException.class, () -> existencia.reservar(6));
        assertEquals(5, existencia.getCantidadFisica());
        assertEquals(0, existencia.getCantidadReservada());
    }

    @Test
    void salidaNoPuedeConsumirUnidadesReservadas() {
        Existencia existencia = new Existencia(1L, 2L, 10, BigDecimal.TEN);
        existencia.reservar(7);

        assertThrows(IllegalArgumentException.class, () -> existencia.registrarSalida(4));
        assertEquals(10, existencia.getCantidadFisica());
        assertEquals(7, existencia.getCantidadReservada());
    }

    @Test
    void entradaCalculaElCostoPromedioPonderado() {
        Existencia existencia = new Existencia(1L, 2L, 10, BigDecimal.TEN);

        existencia.registrarEntrada(10, BigDecimal.valueOf(20));

        assertEquals(20, existencia.getCantidadFisica());
        assertEquals(0, existencia.getCantidadReservada());
        assertEquals(15, existencia.getCostoPromedio().doubleValue(), 0.0001);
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
