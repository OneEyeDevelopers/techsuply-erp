package com.techsupply.erp.maestra.datos;

import com.techsupply.erp.maestra.dominio.LineaProducto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LineaProductoRepository extends JpaRepository<LineaProducto, Long>,
        JpaSpecificationExecutor<LineaProducto> {

    List<LineaProducto> findAllByOrderByNivelAscCodigoAsc();
}
