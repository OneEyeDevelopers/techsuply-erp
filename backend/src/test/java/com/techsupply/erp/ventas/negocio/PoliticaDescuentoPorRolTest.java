package com.techsupply.erp.ventas.negocio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.techsupply.erp.seguridad.dominio.Usuario;
import com.techsupply.erp.ventas.dominio.DetalleOV;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PoliticaDescuentoPorRolTest {

    private final PoliticaDescuentoPorRol politica = new PoliticaDescuentoPorRol();

    @Test
    void calculaMontoDescuentoYVerificaUmbralAutorizacion() {
        DetalleOV lineaSinAuth = mock(DetalleOV.class);
        when(lineaSinAuth.subtotal()).thenReturn(new BigDecimal("1000.00"));
        when(lineaSinAuth.getDescuentoPct()).thenReturn(new BigDecimal("5.00"));

        Usuario usuario = mock(Usuario.class);

        assertThat(politica.calcular(lineaSinAuth, usuario)).isEqualByComparingTo("50.00");
        assertThat(politica.requiereAutorizacion(lineaSinAuth)).isFalse();

        DetalleOV lineaConAuth = mock(DetalleOV.class);
        when(lineaConAuth.getDescuentoPct()).thenReturn(new BigDecimal("5.01"));
        assertThat(politica.requiereAutorizacion(lineaConAuth)).isTrue();
    }

    @Test
    void rechazaArgumentosNulos() {
        DetalleOV linea = mock(DetalleOV.class);
        Usuario usuario = mock(Usuario.class);

        assertThatThrownBy(() -> politica.calcular(null, usuario))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> politica.calcular(linea, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> politica.requiereAutorizacion(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
