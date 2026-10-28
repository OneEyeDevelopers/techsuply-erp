package com.techsupply.erp.compras.rest;

import com.techsupply.erp.compras.dominio.OrdenCompra;
import org.springframework.stereotype.Component;

@Component
public class OrdenCompraMapper {

    public OrdenCompraRespuesta aRespuesta(OrdenCompra orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden de compra es obligatoria");
        }
        return new OrdenCompraRespuesta(orden.getId(), orden.getNumero(), orden.getFecha(),
                orden.getEstado(), orden.getTotal());
    }
}
