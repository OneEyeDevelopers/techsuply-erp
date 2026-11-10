package com.techsupply.erp.inventario.datos;

import com.techsupply.erp.inventario.dominio.Existencia;
import com.techsupply.erp.maestra.dominio.Almacen;
import com.techsupply.erp.maestra.dominio.Producto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExistenciaRepository extends JpaRepository<Existencia, Long> {
    Optional<Existencia> findByProductoAndAlmacen(Producto producto, Almacen almacen);
}
