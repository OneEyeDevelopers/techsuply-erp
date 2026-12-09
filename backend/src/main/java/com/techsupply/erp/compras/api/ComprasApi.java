package com.techsupply.erp.compras.api;

import com.techsupply.erp.compras.dominio.OrdenCompra;

public interface ComprasApi {

    OrdenCompra crearDesdeRequisicion(Long requisicionId);

    OrdenCompra emitir(Long id);

    /** Lectura contable de una recepción confirmada (base e IVA). */
    RecepcionContableDto consultarRecepcion(Long recepcionId);

    /** Lectura contable de una devolución a proveedor (base e IVA). */
    DevolucionContableDto consultarDevolucion(Long devolucionId);

    /** Lectura contable de una orden de compra (compromiso). */
    OrdenContableDto consultarOrden(Long ordenId);
}
