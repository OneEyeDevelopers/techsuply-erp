package com.techsupply.erp.reporteria.datos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardConsultasRepository {

    public static final ZoneId ZONA_MEXICO = ZoneId.of("America/Mexico_City");

    @PersistenceContext
    private EntityManager entityManager;

    public BigDecimal sumarVentasNetasFacturadas(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(monto_base), 0)
                FROM facturas
                WHERE fecha >= :desde AND fecha <= :hasta
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getSingleResult();
        return aBigDecimal(res);
    }

    public BigDecimal sumarTotalFacturadoConImpuestos(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(monto_base + impuestos), 0)
                FROM facturas
                WHERE fecha >= :desde AND fecha <= :hasta
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getSingleResult();
        return aBigDecimal(res);
    }

    public long contarFacturasEmitidas(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM facturas
                WHERE fecha >= :desde AND fecha <= :hasta
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getSingleResult();
        return aLong(res);
    }

    public BigDecimal sumarCobranza(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(monto), 0)
                FROM pagos
                WHERE fecha >= :desde AND fecha <= :hasta
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getSingleResult();
        return aBigDecimal(res);
    }

    public BigDecimal sumarCarteraPorCobrarTotal() {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(f.monto_base + f.impuestos), 0)
                     - COALESCE((SELECT SUM(p.monto) FROM pagos p), 0)
                FROM facturas f
                """)
                .getSingleResult();
        return aBigDecimal(res).max(BigDecimal.ZERO);
    }

    public BigDecimal sumarCarteraVencida(LocalDate fechaCorte) {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(GREATEST((f.monto_base + f.impuestos) - COALESCE(pag.pagado, 0), 0)), 0)
                FROM facturas f
                LEFT JOIN (
                    SELECT factura_id, SUM(monto) AS pagado
                    FROM pagos
                    GROUP BY factura_id
                ) pag ON pag.factura_id = f.id
                WHERE f.fecha_vencimiento < :corte
                """)
                .setParameter("corte", Date.valueOf(fechaCorte))
                .getSingleResult();
        return aBigDecimal(res);
    }

    public long contarOrdenesVentaActivas(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM ordenes_venta
                WHERE fecha >= :inicio AND fecha < :fin
                  AND estado NOT IN ('CANCELADA')
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getSingleResult();
        return aLong(res);
    }

    public long contarCotizacionesPendientes(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM cotizaciones
                WHERE fecha >= :inicio AND fecha < :fin
                  AND estado IN ('BORRADOR', 'ENVIADA')
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getSingleResult();
        return aLong(res);
    }

    public BigDecimal sumarOrdenesCompraPeriodo(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(total), 0)
                FROM ordenes_compra
                WHERE fecha >= :inicio AND fecha < :fin
                  AND estado <> 'CANCELADA'
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getSingleResult();
        return aBigDecimal(res);
    }

    public long contarOrdenesCompraActivas() {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM ordenes_compra
                WHERE estado IN ('BORRADOR', 'EMITIDA', 'PARCIAL')
                """)
                .getSingleResult();
        return aLong(res);
    }

    public long contarRequisicionesPendientes() {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM requisiciones
                WHERE estado IN ('BORRADOR', 'PENDIENTE_AUTORIZACION')
                """)
                .getSingleResult();
        return aLong(res);
    }

    public long contarRecepcionesPeriodo(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM recepciones
                WHERE fecha >= :inicio AND fecha < :fin
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getSingleResult();
        return aLong(res);
    }

    public BigDecimal sumarCuentasPorPagarPendientes() {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(GREATEST(cxp.monto - COALESCE(pp.pagado, 0), 0)), 0)
                FROM cuentas_por_pagar cxp
                LEFT JOIN (
                    SELECT cuenta_por_pagar_id, SUM(monto) AS pagado
                    FROM pagos_proveedor
                    GROUP BY cuenta_por_pagar_id
                ) pp ON pp.cuenta_por_pagar_id = cxp.id
                WHERE cxp.estado IN ('PENDIENTE', 'PARCIAL')
                """)
                .getSingleResult();
        return aBigDecimal(res);
    }

    public BigDecimal sumarValorInventario() {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(cantidad_fisica * costo_promedio), 0)
                FROM existencias
                """)
                .getSingleResult();
        return aBigDecimal(res);
    }

    public long sumarUnidadesDisponibles() {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(cantidad_fisica - cantidad_reservada), 0)
                FROM existencias
                """)
                .getSingleResult();
        return aLong(res);
    }

    public long contarAlertasInventarioActivas() {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM alertas
                WHERE estado = 'ACTIVA'
                """)
                .getSingleResult();
        return aLong(res);
    }

    public long contarMovimientosInventario(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM movimientos_inventario
                WHERE fecha >= :inicio AND fecha < :fin
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getSingleResult();
        return aLong(res);
    }

    public BigDecimal calcularUtilidadNetaContable(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(
                    CASE c.tipo
                        WHEN 'INGRESOS' THEN (p.haber - p.debe)
                        WHEN 'COSTOS' THEN -(p.debe - p.haber)
                        WHEN 'GASTOS' THEN -(p.debe - p.haber)
                        ELSE 0
                    END
                ), 0)
                FROM partidas_asiento p
                JOIN asientos_contables a ON a.id = p.asiento_id
                JOIN cuentas_contables c ON c.id = p.cuenta_contable_id
                WHERE a.fecha >= :desde AND a.fecha <= :hasta
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getSingleResult();
        return aBigDecimal(res);
    }

    public BigDecimal calcularSaldoEfectivoBancos(LocalDate fechaCorte) {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(p.debe - p.haber), 0)
                FROM partidas_asiento p
                JOIN asientos_contables a ON a.id = p.asiento_id
                JOIN cuentas_contables c ON c.id = p.cuenta_contable_id
                WHERE c.codigo = '1101'
                  AND a.fecha <= :corte
                """)
                .setParameter("corte", Date.valueOf(fechaCorte))
                .getSingleResult();
        return aBigDecimal(res);
    }

    public long contarAsientosContables(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM asientos_contables
                WHERE fecha >= :desde AND fecha <= :hasta
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getSingleResult();
        return aLong(res);
    }

    public long contarEmpleadosActivos() {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM empleados
                WHERE activo = TRUE
                """)
                .getSingleResult();
        return aLong(res);
    }

    public BigDecimal sumarNominaNetaPeriodo(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COALESCE(SUM(r.percepciones_brutas - r.descuento_faltas - r.retencion), 0)
                FROM recibos_nomina r
                JOIN periodos_nomina pn ON pn.id = r.periodo_nomina_id
                WHERE pn.fecha_fin >= :desde AND pn.fecha_inicio <= :hasta
                  AND pn.estado IN ('APROBADA', 'PAGADA')
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getSingleResult();
        return aBigDecimal(res);
    }

    public long contarEventosAuditoria(LocalDate desde, LocalDate hasta) {
        Object res = entityManager.createNativeQuery("""
                SELECT COUNT(*)
                FROM auditoria
                WHERE fecha >= :inicio AND fecha < :fin
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getSingleResult();
        return aLong(res);
    }

    private static Instant inicioDia(LocalDate fecha) {
        return fecha.atStartOfDay(ZONA_MEXICO).toInstant();
    }

    private static Instant finDiaExclusivo(LocalDate fecha) {
        return fecha.plusDays(1).atStartOfDay(ZONA_MEXICO).toInstant();
    }

    private static BigDecimal aBigDecimal(Object valor) {
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        if (valor instanceof BigDecimal bd) {
            return bd;
        }
        return new BigDecimal(valor.toString());
    }

    private static long aLong(Object valor) {
        if (valor == null) {
            return 0L;
        }
        if (valor instanceof Number n) {
            return n.longValue();
        }
        return Long.parseLong(valor.toString());
    }
}
