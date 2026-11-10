package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.seguridad.dominio.Usuario;
import com.techsupply.erp.ventas.dominio.DetalleOV;
import java.math.BigDecimal;

public interface PoliticaDescuento {
    BigDecimal calcular(DetalleOV linea, Usuario usuario);
    boolean requiereAutorizacion(DetalleOV linea);
}
