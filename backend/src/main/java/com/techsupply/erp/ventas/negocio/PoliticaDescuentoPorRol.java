package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.seguridad.dominio.Usuario;
import com.techsupply.erp.ventas.dominio.DetalleOV;
import java.math.BigDecimal;

public class PoliticaDescuentoPorRol implements PoliticaDescuento {

    private static final BigDecimal MAXIMO_SIN_AUTORIZACION = BigDecimal.valueOf(5);

    @Override
    public BigDecimal calcular(DetalleOV linea, Usuario usuario) {
        if (linea == null || usuario == null) {
            throw new IllegalArgumentException("Línea y usuario son obligatorios");
        }
        return linea.subtotal().multiply(linea.getDescuentoPct())
                .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
    }

    @Override
    public boolean requiereAutorizacion(DetalleOV linea) {
        if (linea == null) {
            throw new IllegalArgumentException("La línea es obligatoria");
        }
        return linea.getDescuentoPct().compareTo(MAXIMO_SIN_AUTORIZACION) > 0;
    }
}
