package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.contabilidad.api.BalanceGeneralDto;
import com.techsupply.erp.contabilidad.api.EstadoResultadosDto;
import com.techsupply.erp.contabilidad.api.FlujoCajaDto;
import com.techsupply.erp.contabilidad.api.LineaEstadoFinancieroDto;
import com.techsupply.erp.contabilidad.api.RenglonFlujoCajaDto;
import com.techsupply.erp.contabilidad.datos.CuentaContableRepository;
import com.techsupply.erp.contabilidad.datos.PartidaAsientoRepository;
import com.techsupply.erp.contabilidad.dominio.CuentaContable;
import com.techsupply.erp.contabilidad.dominio.Naturaleza;
import com.techsupply.erp.contabilidad.dominio.OrigenAsiento;
import com.techsupply.erp.contabilidad.dominio.PartidaAsiento;
import com.techsupply.erp.contabilidad.dominio.TipoCuenta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstadosFinancierosService {

    private static final String CUENTA_EFECTIVO = "1101";

    private final CuentaContableRepository cuentaRepository;
    private final PartidaAsientoRepository partidaRepository;
    private final ValidadorNegocio validador;

    public EstadosFinancierosService(CuentaContableRepository cuentaRepository,
            PartidaAsientoRepository partidaRepository,
            ValidadorNegocio validador) {
        this.cuentaRepository = cuentaRepository;
        this.partidaRepository = partidaRepository;
        this.validador = validador;
    }

    @Transactional(readOnly = true)
    public EstadoResultadosDto generarEstadoResultados(LocalDate desde, LocalDate hasta) {
        LocalDate fechaDesde = desde != null ? desde : LocalDate.now(AsientoService.ZONA_MEXICO).withDayOfMonth(1);
        LocalDate fechaHasta = hasta != null ? hasta : LocalDate.now(AsientoService.ZONA_MEXICO);
        validador.exigir(!fechaHasta.isBefore(fechaDesde), "hasta",
                "La fecha final no puede ser anterior a la fecha inicial");

        Map<Long, BigDecimal[]> saldos = mapearSaldos(fechaDesde, fechaHasta);

        List<LineaEstadoFinancieroDto> ingresos = new ArrayList<>();
        List<LineaEstadoFinancieroDto> costos = new ArrayList<>();
        List<LineaEstadoFinancieroDto> gastos = new ArrayList<>();
        BigDecimal totalIngresos = BigDecimal.ZERO;
        BigDecimal totalCostos = BigDecimal.ZERO;
        BigDecimal totalGastos = BigDecimal.ZERO;

        for (CuentaContable cuenta : cuentaRepository.findAllByOrderByCodigoAsc()) {
            BigDecimal[] s = saldos.get(cuenta.getId());
            if (s == null) {
                continue;
            }
            BigDecimal movDebe = s[2];
            BigDecimal movHaber = s[3];
            BigDecimal importe = saldoPorNaturaleza(cuenta.getNaturaleza(), movDebe, movHaber);
            if (importe.signum() == 0) {
                continue;
            }
            LineaEstadoFinancieroDto linea = new LineaEstadoFinancieroDto(
                    cuenta.getId(), cuenta.getCodigo(), cuenta.getNombre(), importe);
            if (cuenta.getTipo() == TipoCuenta.INGRESOS) {
                ingresos.add(linea);
                totalIngresos = totalIngresos.add(importe);
            } else if (cuenta.getTipo() == TipoCuenta.COSTOS) {
                costos.add(linea);
                totalCostos = totalCostos.add(importe);
            } else if (cuenta.getTipo() == TipoCuenta.GASTOS) {
                gastos.add(linea);
                totalGastos = totalGastos.add(importe);
            }
        }

        BigDecimal utilidadBruta = totalIngresos.subtract(totalCostos);
        BigDecimal utilidadNeta = utilidadBruta.subtract(totalGastos);

        return new EstadoResultadosDto(
                fechaDesde,
                fechaHasta,
                ingresos,
                totalIngresos,
                costos,
                totalCostos,
                utilidadBruta,
                gastos,
                totalGastos,
                utilidadNeta);
    }

    @Transactional(readOnly = true)
    public BalanceGeneralDto generarBalanceGeneral(LocalDate fechaCorte) {
        LocalDate corte = fechaCorte != null ? fechaCorte : LocalDate.now(AsientoService.ZONA_MEXICO);
        Map<Long, BigDecimal[]> saldos = mapearSaldos(corte, corte);

        List<LineaEstadoFinancieroDto> activos = new ArrayList<>();
        List<LineaEstadoFinancieroDto> pasivos = new ArrayList<>();
        List<LineaEstadoFinancieroDto> capital = new ArrayList<>();

        BigDecimal totalActivos = BigDecimal.ZERO;
        BigDecimal totalPasivos = BigDecimal.ZERO;
        BigDecimal totalCapitalBase = BigDecimal.ZERO;
        BigDecimal ingresosAcum = BigDecimal.ZERO;
        BigDecimal costosAcum = BigDecimal.ZERO;
        BigDecimal gastosAcum = BigDecimal.ZERO;

        for (CuentaContable cuenta : cuentaRepository.findAllByOrderByCodigoAsc()) {
            BigDecimal[] s = saldos.get(cuenta.getId());
            if (s == null) {
                continue;
            }
            BigDecimal acumDebe = s[0].add(s[2]);
            BigDecimal acumHaber = s[1].add(s[3]);
            BigDecimal importe = saldoPorNaturaleza(cuenta.getNaturaleza(), acumDebe, acumHaber);
            if (importe.signum() == 0) {
                continue;
            }
            LineaEstadoFinancieroDto linea = new LineaEstadoFinancieroDto(
                    cuenta.getId(), cuenta.getCodigo(), cuenta.getNombre(), importe);

            switch (cuenta.getTipo()) {
                case ACTIVO -> {
                    activos.add(linea);
                    totalActivos = totalActivos.add(importe);
                }
                case PASIVO -> {
                    pasivos.add(linea);
                    totalPasivos = totalPasivos.add(importe);
                }
                case CAPITAL -> {
                    capital.add(linea);
                    totalCapitalBase = totalCapitalBase.add(importe);
                }
                case INGRESOS -> ingresosAcum = ingresosAcum.add(importe);
                case COSTOS -> costosAcum = costosAcum.add(importe);
                case GASTOS -> gastosAcum = gastosAcum.add(importe);
            }
        }

        BigDecimal resultadoEjercicio = ingresosAcum.subtract(costosAcum).subtract(gastosAcum);
        if (resultadoEjercicio.signum() != 0) {
            capital.add(new LineaEstadoFinancieroDto(
                    null, "3103-RES", "Resultado del ejercicio", resultadoEjercicio));
        }

        BigDecimal totalCapital = totalCapitalBase.add(resultadoEjercicio);
        BigDecimal totalPasivoMasCapital = totalPasivos.add(totalCapital);
        boolean cuadrado = totalActivos.compareTo(totalPasivoMasCapital) == 0;

        return new BalanceGeneralDto(
                corte,
                activos,
                totalActivos,
                pasivos,
                totalPasivos,
                capital,
                resultadoEjercicio,
                totalCapital,
                totalPasivoMasCapital,
                cuadrado);
    }

    @Transactional(readOnly = true)
    public FlujoCajaDto generarFlujoCajaDirecto(LocalDate desde, LocalDate hasta) {
        LocalDate fechaDesde = desde != null ? desde : LocalDate.now(AsientoService.ZONA_MEXICO).withDayOfMonth(1);
        LocalDate fechaHasta = hasta != null ? hasta : LocalDate.now(AsientoService.ZONA_MEXICO);
        validador.exigir(!fechaHasta.isBefore(fechaDesde), "hasta",
                "La fecha final no puede ser anterior a la fecha inicial");

        BigDecimal iniDebe = BigDecimal.ZERO;
        BigDecimal iniHaber = BigDecimal.ZERO;
        List<Object[]> previo = partidaRepository.sumarAntesDeFechaPorCodigo(CUENTA_EFECTIVO, fechaDesde);
        if (previo != null && !previo.isEmpty() && previo.get(0) != null) {
            iniDebe = aBigDecimal(previo.get(0)[0]);
            iniHaber = aBigDecimal(previo.get(0)[1]);
        }
        BigDecimal saldoInicial = iniDebe.subtract(iniHaber);

        Map<String, BigDecimal[]> acumuladoPorConcepto = new LinkedHashMap<>();
        acumuladoPorConcepto.put("Cobros a clientes", new BigDecimal[] {BigDecimal.ZERO, BigDecimal.ZERO});
        acumuladoPorConcepto.put("Pagos a proveedores", new BigDecimal[] {BigDecimal.ZERO, BigDecimal.ZERO});
        acumuladoPorConcepto.put("Pagos de nómina y personal", new BigDecimal[] {BigDecimal.ZERO, BigDecimal.ZERO});
        acumuladoPorConcepto.put("Otros movimientos de efectivo", new BigDecimal[] {BigDecimal.ZERO, BigDecimal.ZERO});

        List<PartidaAsiento> movimientosEfectivo = partidaRepository
                .listarMovimientosPorCodigoCuenta(CUENTA_EFECTIVO, fechaDesde, fechaHasta);

        for (PartidaAsiento partida : movimientosEfectivo) {
            String concepto = clasificarConceptoDirecto(partida.getAsiento().getOrigenTipo());
            BigDecimal[] par = acumuladoPorConcepto.get(concepto);
            par[0] = par[0].add(partida.getDebe());
            par[1] = par[1].add(partida.getHaber());
        }

        List<RenglonFlujoCajaDto> conceptos = new ArrayList<>();
        BigDecimal totalEntradas = BigDecimal.ZERO;
        BigDecimal totalSalidas = BigDecimal.ZERO;

        for (Map.Entry<String, BigDecimal[]> entry : acumuladoPorConcepto.entrySet()) {
            BigDecimal entradas = entry.getValue()[0];
            BigDecimal salidas = entry.getValue()[1];
            if (entradas.signum() == 0 && salidas.signum() == 0) {
                continue;
            }
            BigDecimal neto = entradas.subtract(salidas);
            conceptos.add(new RenglonFlujoCajaDto(
                    entry.getKey(),
                    "OPERACION",
                    entradas,
                    salidas,
                    neto));
            totalEntradas = totalEntradas.add(entradas);
            totalSalidas = totalSalidas.add(salidas);
        }

        BigDecimal flujoNeto = totalEntradas.subtract(totalSalidas);
        BigDecimal saldoFinal = saldoInicial.add(flujoNeto);

        return new FlujoCajaDto(
                fechaDesde,
                fechaHasta,
                saldoInicial,
                conceptos,
                totalEntradas,
                totalSalidas,
                flujoNeto,
                saldoFinal);
    }

    private Map<Long, BigDecimal[]> mapearSaldos(LocalDate desde, LocalDate hasta) {
        Map<Long, BigDecimal[]> mapa = new HashMap<>();
        for (Object[] fila : partidaRepository.resumirSaldosPorCuenta(desde, hasta)) {
            Long id = ((Number) fila[0]).longValue();
            mapa.put(id, new BigDecimal[] {
                    aBigDecimal(fila[1]),
                    aBigDecimal(fila[2]),
                    aBigDecimal(fila[3]),
                    aBigDecimal(fila[4])
            });
        }
        return mapa;
    }

    private static String clasificarConceptoDirecto(OrigenAsiento origen) {
        if (origen == OrigenAsiento.PAGO_CLIENTE) {
            return "Cobros a clientes";
        }
        if (origen == OrigenAsiento.PAGO_PROVEEDOR) {
            return "Pagos a proveedores";
        }
        if (origen == OrigenAsiento.NOMINA_PAGADA) {
            return "Pagos de nómina y personal";
        }
        return "Otros movimientos de efectivo";
    }

    private static BigDecimal saldoPorNaturaleza(Naturaleza naturaleza, BigDecimal debe, BigDecimal haber) {
        return naturaleza == Naturaleza.DEUDORA
                ? debe.subtract(haber)
                : haber.subtract(debe);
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
}
