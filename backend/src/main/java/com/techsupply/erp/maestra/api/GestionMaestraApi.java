package com.techsupply.erp.maestra.api;

import java.math.BigDecimal;
import java.util.List;

public interface GestionMaestraApi {

    ProductoDto consultarProducto(Long productoId);

    List<ProductoDto> consultarProductos(List<Long> productoIds);

    List<Long> buscarIdsProducto(String texto);

    ProveedorDto consultarProveedor(Long proveedorId);

    AlmacenDto consultarAlmacen(Long almacenId);

    List<AlmacenDto> consultarAlmacenes(List<Long> almacenIds);

    Long consultarDepartamentoPorCodigo(String codigo);

    ClienteDto consultarCliente(Long clienteId);

    EmpleadoDto consultarEmpleado(Long empleadoId);

    void registrarPrecio(Long proveedorId, Long productoId, BigDecimal precio, Long ordenCompraId);

    java.util.List<HistorialPrecioDto> historialPrecios(Long proveedorId);
}
