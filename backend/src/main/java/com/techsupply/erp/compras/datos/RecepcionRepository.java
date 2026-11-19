package com.techsupply.erp.compras.datos;

import com.techsupply.erp.compras.dominio.Recepcion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RecepcionRepository extends JpaRepository<Recepcion, Long>,
        JpaSpecificationExecutor<Recepcion> {
    List<Recepcion> findAllByOrdenCompra_Id(Long ordenCompraId);
}
