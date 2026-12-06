package com.techsupply.erp.compras.datos;

import com.techsupply.erp.compras.dominio.EstadoRequisicion;
import com.techsupply.erp.compras.dominio.Requisicion;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RequisicionRepository extends JpaRepository<Requisicion, Long>,
        JpaSpecificationExecutor<Requisicion> {

    Optional<Requisicion> findFirstByDetalles_ProductoIdAndEstadoIn(
            Long productoId, Collection<EstadoRequisicion> estados);
}
