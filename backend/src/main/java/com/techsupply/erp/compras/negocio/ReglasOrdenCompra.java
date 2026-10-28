package com.techsupply.erp.compras.negocio;

import com.techsupply.erp.compras.dominio.OrdenCompra;
import org.springframework.stereotype.Component;

@Component
public class ReglasOrdenCompra {

    public void validarEmision(OrdenCompra orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden de compra es obligatoria");
        }
        if (orden.getDetalles().isEmpty()) {
            throw new IllegalStateException("La orden de compra debe tener detalles");
        }
    }
}
