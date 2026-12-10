package com.techsupply.erp.ventas.datos;

import com.techsupply.erp.ventas.dominio.Factura;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FacturaRepository extends JpaRepository<Factura, Long> {

    Optional<Factura> findByRemisionId(Long remisionId);

    List<Factura> findAllByOrderByFechaDescIdDesc();

    @Query("""
            SELECT COALESCE(SUM(
                (f.montoBase + f.impuestos) - COALESCE((SELECT SUM(p.monto) FROM Pago p WHERE p.factura = f), 0)
            ), 0)
            FROM Factura f
            WHERE f.remision.ordenVenta.cliente.id = :clienteId
            """)
    BigDecimal sumarSaldoPendientePorCliente(@Param("clienteId") Long clienteId);
}
