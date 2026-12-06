package com.techsupply.erp.maestra.datos;

import com.techsupply.erp.maestra.dominio.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductoRepository extends JpaRepository<Producto, Long>,
        JpaSpecificationExecutor<Producto> {

    List<Producto> findAllBySkuContainingIgnoreCaseOrDescripcionContainingIgnoreCase(
            String sku, String descripcion);
}
