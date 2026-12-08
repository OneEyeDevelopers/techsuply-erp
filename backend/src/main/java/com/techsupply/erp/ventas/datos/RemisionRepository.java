package com.techsupply.erp.ventas.datos;

import com.techsupply.erp.ventas.dominio.Remision;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RemisionRepository extends JpaRepository<Remision, Long>, JpaSpecificationExecutor<Remision> {

    Optional<Remision> findByOrdenVenta_Id(Long ordenVentaId);
}
