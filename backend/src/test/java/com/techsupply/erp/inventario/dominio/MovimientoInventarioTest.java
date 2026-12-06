package com.techsupply.erp.inventario.dominio;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class MovimientoInventarioTest {

    @Test
    void requiereExactamenteUnDocumentoOrigen() {
        assertThrows(IllegalArgumentException.class, () -> new MovimientoInventario(
                1L, 1L, TipoMovimiento.ENTRADA, MotivoMovimiento.COMPRA,
                2, BigDecimal.TEN, Instant.now(), null,
                null, null, null, null, 1L));

        assertThrows(IllegalArgumentException.class, () -> new MovimientoInventario(
                1L, 1L, TipoMovimiento.ENTRADA, MotivoMovimiento.COMPRA,
                2, BigDecimal.TEN, Instant.now(), null,
                5L, 6L, null, null, 1L));
    }

    @Test
    void requiereUsuarioDeAuditoria() {
        assertThrows(IllegalArgumentException.class, () -> new MovimientoInventario(
                1L, 1L, TipoMovimiento.ENTRADA, MotivoMovimiento.COMPRA,
                2, BigDecimal.TEN, Instant.now(), null,
                5L, null, null, null, null));
    }
}
