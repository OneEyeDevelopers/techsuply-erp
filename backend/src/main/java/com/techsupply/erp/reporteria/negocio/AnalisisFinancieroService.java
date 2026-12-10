package com.techsupply.erp.reporteria.negocio;

import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.inventario.api.AnalisisAbcDto;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.reporteria.api.MargenOperativoDto;
import com.techsupply.erp.reporteria.api.RentabilidadClienteDto;
import com.techsupply.erp.reporteria.api.ResumenAbcReporteDto;
import com.techsupply.erp.reporteria.datos.AnalisisFinancieroRepository;
import com.techsupply.erp.reporteria.datos.ReportesConsultasRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnalisisFinancieroService {

    private final AnalisisFinancieroRepository analisisRepository;
    private final InventarioApi inventarioApi;
    private final ValidadorNegocio validador;

    public AnalisisFinancieroService(AnalisisFinancieroRepository analisisRepository,
            InventarioApi inventarioApi,
            ValidadorNegocio validador) {
        this.analisisRepository = analisisRepository;
        this.inventarioApi = inventarioApi;
        this.validador = validador;
    }

    /** RF-042: Rentabilidad por cliente (ingresos netos menos costo de ventas). */
    @Transactional(readOnly = true)
    public List<RentabilidadClienteDto> rentabilidadPorCliente(LocalDate desde, LocalDate hasta) {
        LocalDate[] rango = resolverRango(desde, hasta);
        return analisisRepository.consultarRentabilidadClientes(rango[0], rango[1]).stream()
                .map(fila -> {
                    BigDecimal utilidad = fila.ingresosNetos().subtract(fila.costoVentas())
                            .setScale(2, RoundingMode.HALF_UP);
                    BigDecimal margenPct = calcularPorcentaje(utilidad, fila.ingresosNetos());
                    return new RentabilidadClienteDto(
                            fila.clienteId(),
                            fila.cliente(),
                            fila.facturas(),
                            fila.ingresosNetos().setScale(2, RoundingMode.HALF_UP),
                            fila.costoVentas().setScale(2, RoundingMode.HALF_UP),
                            utilidad,
                            margenPct);
                })
                .sorted(Comparator.comparing(RentabilidadClienteDto::utilidadBruta).reversed())
                .toList();
    }

    /** RF-043: Margen operativo del periodo (utilidad operativa sobre ventas netas). */
    @Transactional(readOnly = true)
    public MargenOperativoDto margenOperativo(LocalDate desde, LocalDate hasta) {
        LocalDate[] rango = resolverRango(desde, hasta);
        var totales = analisisRepository.consultarTotalesOperativos(rango[0], rango[1]);

        BigDecimal ingresos = totales.ingresos().setScale(2, RoundingMode.HALF_UP);
        BigDecimal costos = totales.costos().setScale(2, RoundingMode.HALF_UP);
        BigDecimal gastos = totales.gastos().setScale(2, RoundingMode.HALF_UP);

        BigDecimal utilidadBruta = ingresos.subtract(costos).setScale(2, RoundingMode.HALF_UP);
        BigDecimal utilidadOperativa = utilidadBruta.subtract(gastos).setScale(2, RoundingMode.HALF_UP);
        BigDecimal margenOperativoPct = calcularPorcentaje(utilidadOperativa, ingresos);

        return new MargenOperativoDto(
                rango[0],
                rango[1],
                ingresos,
                costos,
                utilidadBruta,
                gastos,
                utilidadOperativa,
                margenOperativoPct);
    }

    /** RF-041: Clasificación ABC reutilizando InventarioApi (RF-018). */
    @Transactional(readOnly = true)
    public ResumenAbcReporteDto reporteAbc() {
        List<AnalisisAbcDto> items = inventarioApi.analisisAbc();
        BigDecimal consumoTotal = items.stream()
                .map(AnalisisAbcDto::valorConsumoAnual)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        long claseA = items.stream().filter(i -> "A".equalsIgnoreCase(i.clase())).count();
        long claseB = items.stream().filter(i -> "B".equalsIgnoreCase(i.clase())).count();
        long claseC = items.stream().filter(i -> "C".equalsIgnoreCase(i.clase())).count();

        return new ResumenAbcReporteDto(
                consumoTotal,
                items.size(),
                claseA,
                claseB,
                claseC,
                items);
    }

    private LocalDate[] resolverRango(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now(ReportesConsultasRepository.ZONA_MEXICO);
        LocalDate inicio = desde != null ? desde : hoy.withDayOfMonth(1);
        LocalDate fin = hasta != null ? hasta : hoy;
        validador.exigir(!fin.isBefore(inicio), "hasta",
                "La fecha final no puede ser anterior a la fecha inicial");
        return new LocalDate[] { inicio, fin };
    }

    private static BigDecimal calcularPorcentaje(BigDecimal numerador, BigDecimal denominador) {
        if (denominador == null || denominador.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return numerador.multiply(BigDecimal.valueOf(100))
                .divide(denominador, 2, RoundingMode.HALF_UP);
    }
}
