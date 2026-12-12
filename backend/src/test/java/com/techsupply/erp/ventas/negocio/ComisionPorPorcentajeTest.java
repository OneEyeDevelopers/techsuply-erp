package com.techsupply.erp.ventas.negocio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import com.techsupply.erp.maestra.dominio.Empleado;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ComisionPorPorcentajeTest {

    @Test
    @DisplayName("CA-024.1-1: Calcula comision sobre ventas cobradas")
    void calculaComisionSobreVentasCobradas() {
        ComisionPorPorcentaje calculadora = new ComisionPorPorcentaje(new BigDecimal("3.5"));
        Empleado vendedor = mock(Empleado.class);

        BigDecimal comision = calculadora.calcular(vendedor, new BigDecimal("2000.00"));
        assertThat(comision).isEqualByComparingTo("70.00");
    }

    @Test
    void validaPorcentajeEnConstructor() {
        assertThatThrownBy(() -> new ComisionPorPorcentaje(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ComisionPorPorcentaje(new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ComisionPorPorcentaje(new BigDecimal("101")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaVendedorOVentasInvalidas() {
        ComisionPorPorcentaje calculadora = new ComisionPorPorcentaje(new BigDecimal("5"));
        Empleado vendedor = mock(Empleado.class);

        assertThatThrownBy(() -> calculadora.calcular(null, new BigDecimal("100")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calculadora.calcular(vendedor, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calculadora.calcular(vendedor, new BigDecimal("-10")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
