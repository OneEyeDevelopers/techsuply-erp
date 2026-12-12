package com.techsupply.erp.reporteria.datos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class AnalisisFinancieroRepository {

    public record FilaCliente(
            Long clienteId,
            String cliente,
            long facturas,
            BigDecimal ingresosNetos,
            BigDecimal costoVentas) {
    }

    public record TotalesOperativos(
            BigDecimal ingresos,
            BigDecimal costos,
            BigDecimal gastos) {
    }

    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<FilaCliente> consultarRentabilidadClientes(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT c.id,
                       c.razon_social,
                       COUNT(DISTINCT f.id) AS num_facturas,
                       COALESCE(SUM(f.monto_base), 0) AS ingresos_netos,
                       COALESCE(SUM(COALESCE(costos.costo_remision, 0)), 0) AS costo_ventas
                FROM facturas f
                JOIN remisiones r ON r.id = f.remision_id
                JOIN ordenes_venta ov ON ov.id = r.orden_venta_id
                JOIN clientes c ON c.id = ov.cliente_id
                LEFT JOIN (
                    SELECT remision_id, SUM(cantidad * costo_unitario) AS costo_remision
                    FROM detalles_remision
                    GROUP BY remision_id
                ) costos ON costos.remision_id = r.id
                WHERE f.fecha >= :desde AND f.fecha <= :hasta
                GROUP BY c.id, c.razon_social
                ORDER BY ingresos_netos DESC
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getResultList();

        return rows.stream().map(r -> new FilaCliente(
                aLong(r[0]),
                r[1] == null ? "" : r[1].toString(),
                aLong(r[2]),
                aDecimal(r[3]),
                aDecimal(r[4]))).toList();
    }

    public TotalesOperativos consultarTotalesOperativos(LocalDate desde, LocalDate hasta) {
        Object[] row = (Object[]) entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(CASE WHEN c.tipo = 'INGRESOS' THEN (p.haber - p.debe) ELSE 0 END), 0) AS ingresos,
                       COALESCE(SUM(CASE WHEN c.tipo = 'COSTOS' THEN (p.debe - p.haber) ELSE 0 END), 0) AS costos,
                       COALESCE(SUM(CASE WHEN c.tipo = 'GASTOS' THEN (p.debe - p.haber) ELSE 0 END), 0) AS gastos
                FROM partidas_asiento p
                JOIN asientos_contables a ON a.id = p.asiento_id
                JOIN cuentas_contables c ON c.id = p.cuenta_contable_id
                WHERE a.fecha >= :desde AND a.fecha <= :hasta
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getSingleResult();

        return new TotalesOperativos(
                aDecimal(row[0]),
                aDecimal(row[1]),
                aDecimal(row[2]));
    }

    private static BigDecimal aDecimal(Object val) {
        if (val == null) {
            return BigDecimal.ZERO;
        }
        if (val instanceof BigDecimal bd) {
            return bd;
        }
        return new BigDecimal(val.toString());
    }

    private static long aLong(Object val) {
        if (val == null) {
            return 0L;
        }
        if (val instanceof Number n) {
            return n.longValue();
        }
        return Long.parseLong(val.toString());
    }
}
