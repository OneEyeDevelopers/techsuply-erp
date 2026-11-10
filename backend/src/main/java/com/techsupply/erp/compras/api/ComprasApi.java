package com.techsupply.erp.compras.api;

import com.techsupply.erp.compras.dominio.OrdenCompra;

public interface ComprasApi {

    OrdenCompra crearDesdeRequisicion(Long requisicionId);

    OrdenCompra emitir(Long id);
}
