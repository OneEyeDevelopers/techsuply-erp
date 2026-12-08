package com.techsupply.erp.ventas.datos;

import com.techsupply.erp.ventas.dominio.EstadoOrdenVenta;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import java.math.BigDecimal;
import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrdenVentaRepository extends JpaRepository<OrdenVenta, Long>, JpaSpecificationExecutor<OrdenVenta> {

    @Query("""
            SELECT COALESCE(SUM(o.total), 0)
            FROM OrdenVenta o
            WHERE o.cliente.id = :clienteId
              AND o.estado IN :estados
            """)
    BigDecimal sumarTotalPorClienteYEstados(
            @Param("clienteId") Long clienteId,
            @Param("estados") Collection<EstadoOrdenVenta> estados);
}
