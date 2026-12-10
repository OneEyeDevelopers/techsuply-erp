package com.techsupply.erp.reporteria.datos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class ReportesConsultasRepository {

    public static final ZoneId ZONA_MEXICO = ZoneId.of("America/Mexico_City");

    @PersistenceContext
    private EntityManager entityManager;

    /** REP-01: Ventas por cliente */
    @SuppressWarnings("unchecked")
    public List<List<String>> ventasPorCliente(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT c.razon_social,
                       COUNT(f.id) AS num_facturas,
                       COALESCE(SUM(f.monto_base), 0) AS subtotal,
                       COALESCE(SUM(f.impuestos), 0) AS iva,
                       COALESCE(SUM(f.monto_base + f.impuestos), 0) AS total_facturado,
                       COALESCE(SUM(COALESCE(pag.cobrado, 0)), 0) AS total_cobrado
                FROM facturas f
                JOIN remisiones r ON r.id = f.remision_id
                JOIN ordenes_venta ov ON ov.id = r.orden_venta_id
                JOIN clientes c ON c.id = ov.cliente_id
                LEFT JOIN (
                    SELECT factura_id, SUM(monto) AS cobrado
                    FROM pagos
                    GROUP BY factura_id
                ) pag ON pag.factura_id = f.id
                WHERE f.fecha >= :desde AND f.fecha <= :hasta
                GROUP BY c.id, c.razon_social
                ORDER BY total_facturado DESC
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getResultList();

        return rows.stream().map(r -> {
            BigDecimal total = aDecimal(r[4]);
            BigDecimal cobrado = aDecimal(r[5]);
            BigDecimal pendiente = total.subtract(cobrado).max(BigDecimal.ZERO);
            return List.of(
                    texto(r[0]),
                    texto(r[1]),
                    moneda(aDecimal(r[2])),
                    moneda(aDecimal(r[3])),
                    moneda(total),
                    moneda(cobrado),
                    moneda(pendiente));
        }).toList();
    }

    /** REP-02: Antigüedad de saldos por cobrar (CxC) */
    @SuppressWarnings("unchecked")
    public List<List<String>> antiguedadSaldosCxc(LocalDate fechaCorte) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT c.razon_social,
                       f.numero,
                       f.fecha,
                       f.fecha_vencimiento,
                       (f.monto_base + f.impuestos) - COALESCE(pag.cobrado, 0) AS saldo
                FROM facturas f
                JOIN remisiones r ON r.id = f.remision_id
                JOIN ordenes_venta ov ON ov.id = r.orden_venta_id
                JOIN clientes c ON c.id = ov.cliente_id
                LEFT JOIN (
                    SELECT factura_id, SUM(monto) AS cobrado
                    FROM pagos
                    GROUP BY factura_id
                ) pag ON pag.factura_id = f.id
                WHERE (f.monto_base + f.impuestos) - COALESCE(pag.cobrado, 0) > 0.009
                ORDER BY f.fecha_vencimiento ASC
                """)
                .getResultList();

        return rows.stream().map(r -> {
            LocalDate vencimiento = aLocalDate(r[3]);
            long diasVencidos = vencimiento != null && fechaCorte.isAfter(vencimiento)
                    ? java.time.temporal.ChronoUnit.DAYS.between(vencimiento, fechaCorte)
                    : 0L;
            String tramo = clasificarTramo(diasVencidos);
            return List.of(
                    texto(r[0]),
                    texto(r[1]),
                    texto(r[2]),
                    texto(r[3]),
                    String.valueOf(diasVencidos),
                    tramo,
                    moneda(aDecimal(r[4])));
        }).toList();
    }

    /** REP-03: Rotación de inventario */
    @SuppressWarnings("unchecked")
    public List<List<String>> rotacionInventario(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT p.sku,
                       p.nombre,
                       COALESCE(ex.stock_actual, 0) AS stock_actual,
                       COALESCE(ex.valor_actual, 0) AS valor_actual,
                       COALESCE(mov.unidades_salida, 0) AS unidades_salida
                FROM productos p
                LEFT JOIN (
                    SELECT producto_id,
                           SUM(cantidad_fisica) AS stock_actual,
                           SUM(cantidad_fisica * costo_promedio) AS valor_actual
                    FROM existencias
                    GROUP BY producto_id
                ) ex ON ex.producto_id = p.id
                LEFT JOIN (
                    SELECT producto_id,
                           SUM(cantidad) AS unidades_salida
                    FROM movimientos_inventario
                    WHERE tipo LIKE 'SALIDA%'
                      AND fecha >= :inicio AND fecha < :fin
                    GROUP BY producto_id
                ) mov ON mov.producto_id = p.id
                WHERE p.activo = TRUE
                ORDER BY unidades_salida DESC, p.sku ASC
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getResultList();

        return rows.stream().map(r -> {
            BigDecimal stock = aDecimal(r[2]);
            BigDecimal salidas = aDecimal(r[4]);
            BigDecimal indice = stock.signum() > 0
                    ? salidas.divide(stock, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            return List.of(
                    texto(r[0]),
                    texto(r[1]),
                    stock.toBigInteger().toString(),
                    salidas.toBigInteger().toString(),
                    moneda(aDecimal(r[3])),
                    indice.toPlainString() + "x");
        }).toList();
    }

    /** REP-04: Balance de prueba */
    @SuppressWarnings("unchecked")
    public List<List<String>> balancePrueba(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT c.codigo,
                       c.nombre,
                       c.tipo,
                       COALESCE(SUM(CASE WHEN a.fecha < :desde THEN p.debe - p.haber ELSE 0 END), 0) AS saldo_ini,
                       COALESCE(SUM(CASE WHEN a.fecha >= :desde AND a.fecha <= :hasta THEN p.debe ELSE 0 END), 0) AS mov_debe,
                       COALESCE(SUM(CASE WHEN a.fecha >= :desde AND a.fecha <= :hasta THEN p.haber ELSE 0 END), 0) AS mov_haber
                FROM cuentas_contables c
                LEFT JOIN partidas_asiento p ON p.cuenta_contable_id = c.id
                LEFT JOIN asientos_contables a ON a.id = p.asiento_id AND a.fecha <= :hasta
                WHERE c.activa = TRUE
                GROUP BY c.id, c.codigo, c.nombre, c.tipo
                ORDER BY c.codigo ASC
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getResultList();

        return rows.stream().map(r -> {
            BigDecimal ini = aDecimal(r[3]);
            BigDecimal debe = aDecimal(r[4]);
            BigDecimal haber = aDecimal(r[5]);
            BigDecimal fin = ini.add(debe).subtract(haber);
            return List.of(
                    texto(r[0]),
                    texto(r[1]),
                    texto(r[2]),
                    moneda(ini),
                    moneda(debe),
                    moneda(haber),
                    moneda(fin));
        }).toList();
    }

    /** REP-05: Estado de resultados */
    @SuppressWarnings("unchecked")
    public List<List<String>> estadoResultados(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT c.tipo,
                       c.codigo,
                       c.nombre,
                       COALESCE(SUM(
                           CASE c.tipo
                               WHEN 'INGRESOS' THEN (p.haber - p.debe)
                               ELSE (p.debe - p.haber)
                           END
                       ), 0) AS importe
                FROM partidas_asiento p
                JOIN asientos_contables a ON a.id = p.asiento_id
                JOIN cuentas_contables c ON c.id = p.cuenta_contable_id
                WHERE c.tipo IN ('INGRESOS', 'COSTOS', 'GASTOS')
                  AND a.fecha >= :desde AND a.fecha <= :hasta
                GROUP BY c.tipo, c.codigo, c.nombre
                ORDER BY c.codigo ASC
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getResultList();

        return rows.stream().map(r -> List.of(
                texto(r[0]),
                texto(r[1]),
                texto(r[2]),
                moneda(aDecimal(r[3])))).toList();
    }

    /** REP-06: Balance general */
    @SuppressWarnings("unchecked")
    public List<List<String>> balanceGeneral(LocalDate fechaCorte) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT c.tipo,
                       c.codigo,
                       c.nombre,
                       COALESCE(SUM(
                           CASE c.naturaleza
                               WHEN 'DEUDORA' THEN (p.debe - p.haber)
                               ELSE (p.haber - p.debe)
                           END
                       ), 0) AS saldo
                FROM partidas_asiento p
                JOIN asientos_contables a ON a.id = p.asiento_id
                JOIN cuentas_contables c ON c.id = p.cuenta_contable_id
                WHERE c.tipo IN ('ACTIVO', 'PASIVO', 'CAPITAL')
                  AND a.fecha <= :corte
                GROUP BY c.tipo, c.codigo, c.nombre
                ORDER BY c.codigo ASC
                """)
                .setParameter("corte", Date.valueOf(fechaCorte))
                .getResultList();

        return rows.stream().map(r -> List.of(
                texto(r[0]),
                texto(r[1]),
                texto(r[2]),
                moneda(aDecimal(r[3])))).toList();
    }

    /** REP-07: Flujo de caja directo */
    @SuppressWarnings("unchecked")
    public List<List<String>> flujoCajaDirecto(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT a.origen_tipo,
                       COALESCE(SUM(p.debe), 0) AS entradas,
                       COALESCE(SUM(p.haber), 0) AS salidas
                FROM partidas_asiento p
                JOIN asientos_contables a ON a.id = p.asiento_id
                JOIN cuentas_contables c ON c.id = p.cuenta_contable_id
                WHERE c.codigo = '1101'
                  AND a.fecha >= :desde AND a.fecha <= :hasta
                GROUP BY a.origen_tipo
                ORDER BY a.origen_tipo ASC
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getResultList();

        return rows.stream().map(r -> {
            BigDecimal ent = aDecimal(r[1]);
            BigDecimal sal = aDecimal(r[2]);
            return List.of(
                    texto(r[0]),
                    moneda(ent),
                    moneda(sal),
                    moneda(ent.subtract(sal)));
        }).toList();
    }

    /** REP-08: Antigüedad de cuentas por pagar (CxP) */
    @SuppressWarnings("unchecked")
    public List<List<String>> antiguedadCxp(LocalDate fechaCorte) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT pr.razon_social,
                       rec.numero,
                       cxp.fecha_emision,
                       cxp.fecha_vencimiento,
                       cxp.monto - COALESCE(pp.pagado, 0) AS saldo
                FROM cuentas_por_pagar cxp
                JOIN recepciones rec ON rec.id = cxp.recepcion_id
                JOIN ordenes_compra oc ON oc.id = rec.orden_compra_id
                JOIN proveedores pr ON pr.id = oc.proveedor_id
                LEFT JOIN (
                    SELECT cuenta_por_pagar_id, SUM(monto) AS pagado
                    FROM pagos_proveedor
                    GROUP BY cuenta_por_pagar_id
                ) pp ON pp.cuenta_por_pagar_id = cxp.id
                WHERE cxp.monto - COALESCE(pp.pagado, 0) > 0.009
                ORDER BY cxp.fecha_vencimiento ASC
                """)
                .getResultList();

        return rows.stream().map(r -> {
            LocalDate venc = aLocalDate(r[3]);
            long dias = venc != null && fechaCorte.isAfter(venc)
                    ? java.time.temporal.ChronoUnit.DAYS.between(venc, fechaCorte)
                    : 0L;
            return List.of(
                    texto(r[0]),
                    texto(r[1]),
                    texto(r[3]),
                    String.valueOf(dias),
                    clasificarTramo(dias),
                    moneda(aDecimal(r[4])));
        }).toList();
    }

    /** REP-09: Compras por proveedor */
    @SuppressWarnings("unchecked")
    public List<List<String>> comprasPorProveedor(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT pr.razon_social,
                       COUNT(oc.id) AS total_oc,
                       COALESCE(SUM(oc.total), 0) AS monto_total
                FROM ordenes_compra oc
                JOIN proveedores pr ON pr.id = oc.proveedor_id
                WHERE oc.fecha >= :inicio AND oc.fecha < :fin
                  AND oc.estado <> 'CANCELADA'
                GROUP BY pr.id, pr.razon_social
                ORDER BY monto_total DESC
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getResultList();

        return rows.stream().map(r -> List.of(
                texto(r[0]),
                texto(r[1]),
                moneda(aDecimal(r[2])))).toList();
    }

    /** REP-10: Órdenes de venta del periodo */
    @SuppressWarnings("unchecked")
    public List<List<String>> ordenesVentaPeriodo(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT ov.numero,
                       c.razon_social,
                       ov.canal,
                       ov.estado,
                       ov.total
                FROM ordenes_venta ov
                JOIN clientes c ON c.id = ov.cliente_id
                WHERE ov.fecha >= :inicio AND ov.fecha < :fin
                ORDER BY ov.fecha DESC
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getResultList();

        return rows.stream().map(r -> List.of(
                texto(r[0]),
                texto(r[1]),
                texto(r[2]),
                texto(r[3]),
                moneda(aDecimal(r[4])))).toList();
    }

    /** REP-11: Cotizaciones por estado */
    @SuppressWarnings("unchecked")
    public List<List<String>> cotizacionesPorEstado(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT estado,
                       COUNT(*) AS cantidad,
                       COALESCE(SUM(total), 0) AS monto
                FROM cotizaciones
                WHERE fecha >= :inicio AND fecha < :fin
                GROUP BY estado
                ORDER BY cantidad DESC
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getResultList();

        return rows.stream().map(r -> List.of(
                texto(r[0]),
                texto(r[1]),
                moneda(aDecimal(r[2])))).toList();
    }

    /** REP-12: Existencias valorizadas por almacén */
    @SuppressWarnings("unchecked")
    public List<List<String>> existenciasValorizadas() {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT a.nombre AS almacen,
                       p.sku,
                       p.nombre AS producto,
                       e.cantidad_fisica,
                       e.cantidad_reservada,
                       e.costo_promedio,
                       (e.cantidad_fisica * e.costo_promedio) AS valor_total
                FROM existencias e
                JOIN almacenes a ON a.id = e.almacen_id
                JOIN productos p ON p.id = e.producto_id
                ORDER BY a.nombre ASC, p.sku ASC
                """)
                .getResultList();

        return rows.stream().map(r -> List.of(
                texto(r[0]),
                texto(r[1]),
                texto(r[2]),
                texto(r[3]),
                texto(r[4]),
                moneda(aDecimal(r[5])),
                moneda(aDecimal(r[6])))).toList();
    }

    /** REP-13: Alertas activas de inventario */
    @SuppressWarnings("unchecked")
    public List<List<String>> alertasInventarioActivas() {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT al.id,
                       al.tipo,
                       p.sku,
                       p.nombre,
                       al.estado
                FROM alertas al
                JOIN productos p ON p.id = al.producto_id
                WHERE al.estado = 'ACTIVA'
                ORDER BY al.fecha_generacion DESC
                """)
                .getResultList();

        return rows.stream().map(r -> List.of(
                texto(r[0]),
                texto(r[1]),
                texto(r[2]),
                texto(r[3]),
                texto(r[4]))).toList();
    }

    /** REP-14: Movimientos de inventario del periodo */
    @SuppressWarnings("unchecked")
    public List<List<String>> movimientosInventarioPeriodo(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT m.tipo,
                       p.sku,
                       p.nombre,
                       COUNT(m.id) AS operaciones,
                       COALESCE(SUM(m.cantidad), 0) AS unidades
                FROM movimientos_inventario m
                JOIN productos p ON p.id = m.producto_id
                WHERE m.fecha >= :inicio AND m.fecha < :fin
                GROUP BY m.tipo, p.sku, p.nombre
                ORDER BY unidades DESC
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getResultList();

        return rows.stream().map(r -> List.of(
                texto(r[0]),
                texto(r[1]),
                texto(r[2]),
                texto(r[3]),
                texto(r[4]))).toList();
    }

    /** REP-15: Resumen de nómina por departamento */
    @SuppressWarnings("unchecked")
    public List<List<String>> nominaPorDepartamento(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT d.nombre,
                       COUNT(r.id) AS recibos,
                       COALESCE(SUM(r.percepciones_brutas), 0) AS percepciones,
                       COALESCE(SUM(r.descuento_faltas + r.retencion), 0) AS deducciones,
                       COALESCE(SUM(r.percepciones_brutas - r.descuento_faltas - r.retencion), 0) AS neto
                FROM recibos_nomina r
                JOIN periodos_nomina pn ON pn.id = r.periodo_nomina_id
                JOIN departamentos d ON d.id = r.departamento_id
                WHERE pn.fecha_fin >= :desde AND pn.fecha_inicio <= :hasta
                GROUP BY d.id, d.nombre
                ORDER BY neto DESC
                """)
                .setParameter("desde", Date.valueOf(desde))
                .setParameter("hasta", Date.valueOf(hasta))
                .getResultList();

        return rows.stream().map(r -> List.of(
                texto(r[0]),
                texto(r[1]),
                moneda(aDecimal(r[2])),
                moneda(aDecimal(r[3])),
                moneda(aDecimal(r[4])))).toList();
    }

    /** REP-16: Bitácora de auditoría del periodo */
    @SuppressWarnings("unchecked")
    public List<List<String>> bitacoraAuditoriaPeriodo(LocalDate desde, LocalDate hasta) {
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT entidad,
                       accion,
                       COUNT(*) AS eventos
                FROM auditoria
                WHERE fecha >= :inicio AND fecha < :fin
                GROUP BY entidad, accion
                ORDER BY eventos DESC
                """)
                .setParameter("inicio", Timestamp.from(inicioDia(desde)))
                .setParameter("fin", Timestamp.from(finDiaExclusivo(hasta)))
                .getResultList();

        return rows.stream().map(r -> List.of(
                texto(r[0]),
                texto(r[1]),
                texto(r[2]))).toList();
    }

    private static String clasificarTramo(long dias) {
        if (dias <= 0) {
            return "Vigente";
        }
        if (dias <= 30) {
            return "1-30 días";
        }
        if (dias <= 60) {
            return "31-60 días";
        }
        if (dias <= 90) {
            return "61-90 días";
        }
        return "+90 días";
    }

    private static Instant inicioDia(LocalDate fecha) {
        return fecha.atStartOfDay(ZONA_MEXICO).toInstant();
    }

    private static Instant finDiaExclusivo(LocalDate fecha) {
        return fecha.plusDays(1).atStartOfDay(ZONA_MEXICO).toInstant();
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

    private static LocalDate aLocalDate(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        if (val instanceof LocalDate ld) {
            return ld;
        }
        return LocalDate.parse(val.toString().substring(0, 10));
    }

    private static String moneda(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String texto(Object val) {
        return val == null ? "" : val.toString();
    }
}
