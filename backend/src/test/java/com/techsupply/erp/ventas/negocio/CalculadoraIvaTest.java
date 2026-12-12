package com.techsupply.erp.ventas.negocio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CalculadoraIvaTest {

    private final CalculadoraIva calculadora = new CalculadoraIva();

    @Test
    @DisplayName("CA-024-1: Calcula iva con redondeo half up")
    void calculaIvaConRedondeoHalfUp() {
        BigDecimal resultado = calculadora.calcular(new BigDecimal("100.00"), new BigDecimal("16"));
        assertThat(resultado).isEqualByComparingTo("16.00");

        BigDecimal redondeado = calculadora.calcular(new BigDecimal("10.33"), new BigDecimal("16"));
        assertThat(redondeado).isEqualByComparingTo("1.65");
    }

    @Test
    void aceptaTasaCeroYBaseCero() {
        assertThat(calculadora.calcular(BigDecimal.ZERO, new BigDecimal("16"))).isEqualByComparingTo("0.00");
        assertThat(calculadora.calcular(new BigDecimal("500.00"), BigDecimal.ZERO)).isEqualByComparingTo("0.00");
    }

    @Test
    void rechazaValoresNulosNegativosOTasaMayorACien() {
        assertThatThrownBy(() -> calculadora.calcular(null, BigDecimal.TEN))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calculadora.calcular(BigDecimal.TEN, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calculadora.calcular(new BigDecimal("-1"), BigDecimal.TEN))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calculadora.calcular(BigDecimal.TEN, new BigDecimal("-0.01")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> calculadora.calcular(BigDecimal.TEN, new BigDecimal("100.01")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
