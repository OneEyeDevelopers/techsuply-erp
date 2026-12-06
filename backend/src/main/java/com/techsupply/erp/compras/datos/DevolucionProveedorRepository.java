package com.techsupply.erp.compras.datos;

import com.techsupply.erp.compras.dominio.DevolucionProveedor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DevolucionProveedorRepository extends JpaRepository<DevolucionProveedor, Long> {

    List<DevolucionProveedor> findAllByDetalleRecepcion_Recepcion_IdOrderByFechaDesc(
            Long recepcionId);

    @Query("""
            select coalesce(sum(d.cantidad), 0)
            from DevolucionProveedor d
            where d.detalleRecepcion.id = :detalleRecepcionId
            """)
    int sumarDevuelto(@Param("detalleRecepcionId") Long detalleRecepcionId);
}
