package com.techsupply.erp.inventario.datos;

import com.techsupply.erp.inventario.dominio.Existencia;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExistenciaRepository extends JpaRepository<Existencia, Long> {
    Optional<Existencia> findByProductoIdAndAlmacenId(Long productoId, Long almacenId);
}
