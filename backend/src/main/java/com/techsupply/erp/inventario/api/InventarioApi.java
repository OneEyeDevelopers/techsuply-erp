package com.techsupply.erp.inventario.api;

public interface InventarioApi {

    int consultarDisponibilidad(Long productoId, Long almacenId);

    void registrarEntradaCompra(Long productoId, Long almacenId, int cantidad,
            java.math.BigDecimal costoUnitario, Long recepcionId, Long usuarioId);
}
