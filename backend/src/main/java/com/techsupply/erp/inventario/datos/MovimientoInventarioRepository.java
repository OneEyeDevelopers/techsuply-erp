package com.techsupply.erp.inventario.datos;

import com.techsupply.erp.inventario.dominio.MovimientoInventario;
import com.techsupply.erp.inventario.dominio.MotivoMovimiento;
import com.techsupply.erp.inventario.dominio.TipoMovimiento;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long>,
        JpaSpecificationExecutor<MovimientoInventario> {

    List<MovimientoInventario> findAllByProductoIdAndAlmacenIdOrderByFechaAscIdAsc(
            Long productoId, Long almacenId);

    List<MovimientoInventario> findAllByProductoIdOrderByFechaAscIdAsc(Long productoId);

    List<MovimientoInventario> findAllByProductoIdInOrderByFechaAscIdAsc(
            Collection<Long> productoIds);

    List<MovimientoInventario> findAllByFechaAfter(Instant fecha);

    boolean existsByProductoId(Long productoId);

    boolean existsByProductoIdAndTipoAndMotivoAndFechaAfter(
            Long productoId, TipoMovimiento tipo, MotivoMovimiento motivo, Instant fecha);
}
