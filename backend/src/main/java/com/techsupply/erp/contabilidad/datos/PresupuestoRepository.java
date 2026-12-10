package com.techsupply.erp.contabilidad.datos;

import com.techsupply.erp.contabilidad.dominio.Presupuesto;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {

    @Query("""
            SELECT COALESCE(SUM(p.monto), 0)
            FROM Presupuesto p
            WHERE p.departamento.id = :departamentoId
              AND p.anio = :anio
              AND p.mes = :mes
            """)
    BigDecimal sumarPresupuestoMes(@Param("departamentoId") Long departamentoId,
            @Param("anio") int anio,
            @Param("mes") int mes);
}
