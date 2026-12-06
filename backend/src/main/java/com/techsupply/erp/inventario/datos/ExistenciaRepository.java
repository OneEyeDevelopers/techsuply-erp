package com.techsupply.erp.inventario.datos;

import com.techsupply.erp.inventario.dominio.Existencia;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface ExistenciaRepository extends JpaRepository<Existencia, Long>,
        JpaSpecificationExecutor<Existencia> {
    Optional<Existencia> findByProductoIdAndAlmacenId(Long productoId, Long almacenId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Existencia e where e.productoId = :productoId and e.almacenId = :almacenId")
    Optional<Existencia> bloquearPorProductoYAlmacen(
            @Param("productoId") Long productoId, @Param("almacenId") Long almacenId);

    List<Existencia> findAllByProductoId(Long productoId);

    List<Existencia> findAllByAlmacenId(Long almacenId);

    @Query("select coalesce(sum(e.cantidadFisica), 0) from Existencia e where e.productoId = :productoId")
    long sumarExistenciaFisica(@Param("productoId") Long productoId);
}
