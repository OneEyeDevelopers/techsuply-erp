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

        BigDecimal baseLinea = new BigDecimal("100.00").multiply(new BigDecimal("10"));
        BigDecimal ivaLinea = calculadora.calcular(baseLinea, new BigDecimal("16"));
        assertThat(baseLinea).isEqualByComparingTo("1000.00");
        assertThat(ivaLinea).isEqualByComparingTo("160.00");
        assertThat(baseLinea.add(ivaLinea)).isEqualByComparingTo("1160.00");
    }

    @Test
    @DisplayName("CA-024-2: Línea con 5 % de descuento calcula base 950, IVA 152 y total 1 102")
    void calculaLineaConDescuentoCincoPorCiento() {
        BigDecimal bruto = new BigDecimal("1000.00");
        BigDecimal baseConDescuento = bruto.subtract(new BigDecimal("50.00"));
        BigDecimal iva = calculadora.calcular(baseConDescuento, new BigDecimal("16"));
        assertThat(baseConDescuento).isEqualByComparingTo("950.00");
        assertThat(iva).isEqualByComparingTo("152.00");
        assertThat(baseConDescuento.add(iva)).isEqualByComparingTo("1102.00");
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
