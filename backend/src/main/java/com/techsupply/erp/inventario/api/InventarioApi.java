package com.techsupply.erp.inventario.api;

import java.math.BigDecimal;
import java.util.List;

public interface InventarioApi {

    int consultarDisponibilidad(Long productoId, Long almacenId);

    java.math.BigDecimal consultarCostoPromedio(Long productoId, Long almacenId);

    void registrarEntradaCompra(Long productoId, Long almacenId, int cantidad,
            BigDecimal costoUnitario, Long recepcionId, Long usuarioId);

    void registrarDevolucionProveedor(Long productoId, Long almacenId, int cantidad,
            BigDecimal costoUnitario, Long devolucionId, Long usuarioId);

    int consultarDisponibilidadTotal(Long productoId);

    /** Lectura contable de un ajuste aplicado (tipo, cantidad, costo y monto). */
    AjusteContableDto consultarAjuste(Long ajusteId);

    /** Análisis ABC de productos según valor de consumo (reutilizable por reportería). */
    List<AnalisisAbcDto> analisisAbc();

    void reservar(Long productoId, Long almacenId, int cantidad);

    void liberar(Long productoId, Long almacenId, int cantidad);

    void registrarSalidaVenta(Long productoId, Long almacenId, int cantidad,
            Long remisionId, Long usuarioId);

    void registrarSalidaAjuste(Long productoId, Long almacenId, int cantidad,
            Long ajusteId, Long usuarioId);

    void registrarEntradaAjuste(Long productoId, Long almacenId, int cantidad,
            Long ajusteId, Long usuarioId);

    void registrarMovimientoAjuste(Long productoId, Long almacenId, int cantidad,
            boolean entrada, Long ajusteId, Long usuarioId);
}
