package com.techsupply.erp.maestra.datos;

import com.techsupply.erp.maestra.dominio.HistorialPrecioProveedor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialPrecioProveedorRepository
        extends JpaRepository<HistorialPrecioProveedor, Long> {

    List<HistorialPrecioProveedor> findByProveedor_IdOrderByFechaDesc(Long proveedorId);

    List<HistorialPrecioProveedor> findByProveedor_IdAndProducto_IdOrderByFechaDesc(
            Long proveedorId, Long productoId);
}
