package com.techsupply.erp.inventario.datos;

import com.techsupply.erp.inventario.dominio.Alerta;
import com.techsupply.erp.inventario.dominio.EstadoAlerta;
import com.techsupply.erp.inventario.dominio.TipoAlerta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AlertaRepository extends JpaRepository<Alerta, Long>,
        JpaSpecificationExecutor<Alerta> {

    Optional<Alerta> findFirstByProductoIdAndTipoAndEstado(
            Long productoId, TipoAlerta tipo, EstadoAlerta estado);

    List<Alerta> findAllByEstadoOrderByFechaGeneracionDesc(EstadoAlerta estado);

    long countByEstado(EstadoAlerta estado);
}
