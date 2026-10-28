package com.techsupply.erp.inventario.api;

public interface InventarioApi {

    int consultarDisponibilidad(Long productoId, Long almacenId);
}
