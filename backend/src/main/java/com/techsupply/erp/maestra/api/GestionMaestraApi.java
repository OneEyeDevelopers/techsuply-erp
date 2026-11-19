package com.techsupply.erp.maestra.api;

import java.math.BigDecimal;

public interface GestionMaestraApi {

    ProductoDto consultarProducto(Long productoId);

    ProveedorDto consultarProveedor(Long proveedorId);

    AlmacenDto consultarAlmacen(Long almacenId);

    Long consultarDepartamentoPorCodigo(String codigo);

    ClienteDto consultarCliente(Long clienteId);

    EmpleadoDto consultarEmpleado(Long empleadoId);

    void registrarPrecio(Long proveedorId, Long productoId, BigDecimal precio, Long ordenCompraId);

    java.util.List<HistorialPrecioDto> historialPrecios(Long proveedorId);
}
