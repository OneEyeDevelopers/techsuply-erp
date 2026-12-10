package com.techsupply.erp.contabilidad.datos;

import com.techsupply.erp.contabilidad.dominio.PartidaAsiento;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PartidaAsientoRepository extends JpaRepository<PartidaAsiento, Long> {

    boolean existsByCuenta_Id(Long cuentaId);

    @Query("""
            SELECT p
            FROM PartidaAsiento p
            JOIN FETCH p.asiento a
            JOIN FETCH p.cuenta c
            WHERE c.id = :cuentaId
              AND a.fecha >= :desde
              AND a.fecha <= :hasta
            ORDER BY a.fecha ASC, a.id ASC, p.linea ASC
            """)
    List<PartidaAsiento> listarMovimientosMayor(
            @Param("cuentaId") Long cuentaId,
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta);

    @Query("""
            SELECT p
            FROM PartidaAsiento p
            JOIN FETCH p.asiento a
            JOIN FETCH p.cuenta c
            WHERE c.codigo = :codigoCuenta
              AND a.fecha >= :desde
              AND a.fecha <= :hasta
            ORDER BY a.fecha ASC, a.id ASC, p.linea ASC
            """)
    List<PartidaAsiento> listarMovimientosPorCodigoCuenta(
            @Param("codigoCuenta") String codigoCuenta,
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta);

    @Query("""
            SELECT COALESCE(SUM(p.debe), 0), COALESCE(SUM(p.haber), 0)
            FROM PartidaAsiento p
            JOIN p.asiento a
            WHERE p.cuenta.id = :cuentaId
              AND a.fecha < :desde
            """)
    List<Object[]> sumarAntesDeFecha(
            @Param("cuentaId") Long cuentaId,
            @Param("desde") LocalDate desde);

    @Query("""
            SELECT COALESCE(SUM(p.debe), 0), COALESCE(SUM(p.haber), 0)
            FROM PartidaAsiento p
            JOIN p.asiento a
            WHERE p.cuenta.codigo = :codigoCuenta
              AND a.fecha < :desde
            """)
    List<Object[]> sumarAntesDeFechaPorCodigo(
            @Param("codigoCuenta") String codigoCuenta,
            @Param("desde") LocalDate desde);

    @Query("""
            SELECT c.id,
                   COALESCE(SUM(CASE WHEN a.fecha < :desde THEN p.debe ELSE 0 END), 0),
                   COALESCE(SUM(CASE WHEN a.fecha < :desde THEN p.haber ELSE 0 END), 0),
                   COALESCE(SUM(CASE WHEN a.fecha >= :desde AND a.fecha <= :hasta THEN p.debe ELSE 0 END), 0),
                   COALESCE(SUM(CASE WHEN a.fecha >= :desde AND a.fecha <= :hasta THEN p.haber ELSE 0 END), 0)
            FROM PartidaAsiento p
            JOIN p.asiento a
            JOIN p.cuenta c
            WHERE a.fecha <= :hasta
            GROUP BY c.id
            """)
    List<Object[]> resumirSaldosPorCuenta(
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta);
}
