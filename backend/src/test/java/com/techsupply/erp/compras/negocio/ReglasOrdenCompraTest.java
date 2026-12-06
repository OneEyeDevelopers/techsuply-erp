package com.techsupply.erp.compras.negocio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.techsupply.erp.compras.dominio.DetalleOC;
import com.techsupply.erp.compras.dominio.OrdenCompra;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReglasOrdenCompraTest {

    private final ReglasOrdenCompra reglas = new ReglasOrdenCompra();

    @Test
    @DisplayName("Una orden nula no puede emitirse")
    void ordenNulaLanza() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> reglas.validarEmision(null));

        assertEquals("La orden de compra es obligatoria", error.getMessage());
    }

    @Test
    @DisplayName("Una orden sin detalles no puede emitirse")
    void ordenSinDetallesLanza() {
        OrdenCompra orden = new OrdenCompra("OC-000001", 1L, 1L);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> reglas.validarEmision(orden));

        assertEquals("La orden de compra debe tener detalles", error.getMessage());
    }

    @Test
    @DisplayName("Una orden con detalles pasa la validación de emisión")
    void ordenConDetallesNoLanza() {
        OrdenCompra orden = new OrdenCompra("OC-000002", 1L, 1L);
        orden.agregarDetalle(new DetalleOC(1L, 2, new BigDecimal("100.00"),
                new BigDecimal("16.00")));

        assertDoesNotThrow(() -> reglas.validarEmision(orden));
    }
}
