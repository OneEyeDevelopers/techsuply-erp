package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.contabilidad.api.AsientoDto;
import com.techsupply.erp.contabilidad.api.BalancePruebaDto;
import com.techsupply.erp.contabilidad.api.MayorGeneralDto;
import com.techsupply.erp.contabilidad.api.MovimientoMayorDto;
import com.techsupply.erp.contabilidad.api.RenglonBalancePruebaDto;
import com.techsupply.erp.contabilidad.datos.AsientoRepository;
import com.techsupply.erp.contabilidad.datos.CuentaContableRepository;
import com.techsupply.erp.contabilidad.datos.PartidaAsientoRepository;
import com.techsupply.erp.contabilidad.dominio.Asiento;
import com.techsupply.erp.contabilidad.dominio.CuentaContable;
import com.techsupply.erp.contabilidad.dominio.Naturaleza;
import com.techsupply.erp.contabilidad.dominio.OrigenAsiento;
import com.techsupply.erp.contabilidad.dominio.PartidaAsiento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultaContableService {

    private final AsientoRepository asientoRepository;
    private final CuentaContableRepository cuentaRepository;
    private final PartidaAsientoRepository partidaRepository;
    private final AsientoService asientoService;
    private final ValidadorNegocio validador;

    public ConsultaContableService(AsientoRepository asientoRepository,
            CuentaContableRepository cuentaRepository,
            PartidaAsientoRepository partidaRepository,
            AsientoService asientoService,
            ValidadorNegocio validador) {
        this.asientoRepository = asientoRepository;
        this.cuentaRepository = cuentaRepository;
        this.partidaRepository = partidaRepository;
        this.asientoService = asientoService;
        this.validador = validador;
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<AsientoDto> listarAsientos(FiltroBusqueda filtro,
            Long periodoId, String origenTipo, Long origenId,
            LocalDate desde, LocalDate hasta) {
        Specification<Asiento> spec = (root, query, cb) -> cb.conjunction();
        if (periodoId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("periodo").get("id"), periodoId));
        }
        if (origenTipo != null && !origenTipo.isBlank()) {
            OrigenAsiento tipo = parsearOrigen(origenTipo);
            spec = spec.and((root, query, cb) -> cb.equal(root.get("origenTipo"), tipo));
        }
        if (origenId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("origenId"), origenId));
        }
        if (desde != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("fecha"), desde));
        }
        if (hasta != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("fecha"), hasta));
        }
        String q = filtro.filtros().get("q");
        if (q != null && !q.isBlank()) {
            String patron = "%" + q.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("numero")), patron),
                    cb.like(cb.lower(root.get("descripcion")), patron),
                    cb.like(cb.lower(cb.coalesce(root.get("origenNumero"), "")), patron)));
        }

        PageRequest pageable = PageRequest.of(
                filtro.pagina(),
                filtro.tamanio(),
                Sort.by(filtro.direccion(), filtro.orden()));
        Page<Asiento> pagina = asientoRepository.findAll(spec, pageable);
        List<AsientoDto> contenido = pagina.getContent().stream()
                .map(asientoService::aDto)
                .toList();
        return new ResultadoPaginado<>(
                contenido,
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages());
    }

    @Transactional(readOnly = true)
    public AsientoDto obtenerAsiento(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El identificador del asiento es obligatorio");
        }
        Asiento asiento = asientoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "No existe asiento contable con identificador " + id));
        return asientoService.aDto(asiento);
    }

    @Transactional(readOnly = true)
    public List<AsientoDto> rastrearPorDocumento(String origenTipo, Long origenId) {
        validador.exigir(origenTipo != null && !origenTipo.isBlank(), "origenTipo",
                "El tipo de documento origen es obligatorio");
        validador.exigir(origenId != null, "origenId",
                "El identificador del documento origen es obligatorio");
        OrigenAsiento tipo = parsearOrigen(origenTipo);
        return asientoRepository.findByOrigenTipoAndOrigenIdOrderByFechaAscIdAsc(tipo, origenId).stream()
                .map(asientoService::aDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public MayorGeneralDto consultarMayorGeneral(Long cuentaId, LocalDate desde, LocalDate hasta) {
        validador.exigir(cuentaId != null, "cuentaId", "La cuenta contable es obligatoria");
        LocalDate fechaDesde = desde != null ? desde : LocalDate.now(AsientoService.ZONA_MEXICO).withDayOfMonth(1);
        LocalDate fechaHasta = hasta != null ? hasta : LocalDate.now(AsientoService.ZONA_MEXICO);
        validador.exigir(!fechaHasta.isBefore(fechaDesde), "hasta",
                "La fecha final no puede ser anterior a la fecha inicial");

        CuentaContable cuenta = cuentaRepository.findById(cuentaId)
                .orElseThrow(() -> new NoSuchElementException(
                        "No existe cuenta contable con identificador " + cuentaId));

        BigDecimal debeAnterior = BigDecimal.ZERO;
        BigDecimal haberAnterior = BigDecimal.ZERO;
        List<Object[]> previo = partidaRepository.sumarAntesDeFecha(cuentaId, fechaDesde);
        if (previo != null && !previo.isEmpty() && previo.get(0) != null) {
            debeAnterior = aBigDecimal(previo.get(0)[0]);
            haberAnterior = aBigDecimal(previo.get(0)[1]);
        }

        BigDecimal saldoInicial = calcularSaldoNeto(cuenta.getNaturaleza(), debeAnterior, haberAnterior);
        BigDecimal saldoCorrido = saldoInicial;
        BigDecimal totalDebe = BigDecimal.ZERO;
        BigDecimal totalHaber = BigDecimal.ZERO;
        List<MovimientoMayorDto> movimientos = new ArrayList<>();

        for (PartidaAsiento partida : partidaRepository.listarMovimientosMayor(cuentaId, fechaDesde, fechaHasta)) {
            Asiento asiento = partida.getAsiento();
            BigDecimal variacion = calcularSaldoNeto(cuenta.getNaturaleza(), partida.getDebe(), partida.getHaber());
            saldoCorrido = saldoCorrido.add(variacion);
            totalDebe = totalDebe.add(partida.getDebe());
            totalHaber = totalHaber.add(partida.getHaber());
            movimientos.add(new MovimientoMayorDto(
                    asiento.getId(),
                    asiento.getNumero(),
                    asiento.getFecha(),
                    asiento.getDescripcion(),
                    asiento.getOrigenTipo().name(),
                    asiento.getOrigenId(),
                    asiento.getOrigenNumero(),
                    partida.getDebe(),
                    partida.getHaber(),
                    saldoCorrido));
        }

        return new MayorGeneralDto(
                cuenta.getId(),
                cuenta.getCodigo(),
                cuenta.getNombre(),
                cuenta.getTipo(),
                cuenta.getNaturaleza(),
                fechaDesde,
                fechaHasta,
                saldoInicial,
                totalDebe,
                totalHaber,
                saldoCorrido,
                movimientos);
    }

    @Transactional(readOnly = true)
    public BalancePruebaDto consultarBalancePrueba(LocalDate desde, LocalDate hasta) {
        LocalDate fechaDesde = desde != null ? desde : LocalDate.now(AsientoService.ZONA_MEXICO).withDayOfMonth(1);
        LocalDate fechaHasta = hasta != null ? hasta : LocalDate.now(AsientoService.ZONA_MEXICO);
        validador.exigir(!fechaHasta.isBefore(fechaDesde), "hasta",
                "La fecha final no puede ser anterior a la fecha inicial");

        Map<Long, BigDecimal[]> resumenPorCuenta = new HashMap<>();
        for (Object[] fila : partidaRepository.resumirSaldosPorCuenta(fechaDesde, fechaHasta)) {
            Long id = ((Number) fila[0]).longValue();
            resumenPorCuenta.put(id, new BigDecimal[] {
                    aBigDecimal(fila[1]),
                    aBigDecimal(fila[2]),
                    aBigDecimal(fila[3]),
                    aBigDecimal(fila[4])
            });
        }

        List<RenglonBalancePruebaDto> renglones = new ArrayList<>();
        BigDecimal totalIniDeudor = BigDecimal.ZERO;
        BigDecimal totalIniAcreedor = BigDecimal.ZERO;
        BigDecimal totalMovDebe = BigDecimal.ZERO;
        BigDecimal totalMovHaber = BigDecimal.ZERO;
        BigDecimal totalFinDeudor = BigDecimal.ZERO;
        BigDecimal totalFinAcreedor = BigDecimal.ZERO;

        for (CuentaContable cuenta : cuentaRepository.findAllByOrderByCodigoAsc()) {
            BigDecimal[] sumas = resumenPorCuenta.getOrDefault(cuenta.getId(),
                    new BigDecimal[] {BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
            BigDecimal iniDebe = sumas[0];
            BigDecimal iniHaber = sumas[1];
            BigDecimal movDebe = sumas[2];
            BigDecimal movHaber = sumas[3];

            if (!cuenta.isActiva()
                    && iniDebe.signum() == 0 && iniHaber.signum() == 0
                    && movDebe.signum() == 0 && movHaber.signum() == 0) {
                continue;
            }

            BigDecimal iniDeudor = BigDecimal.ZERO;
            BigDecimal iniAcreedor = BigDecimal.ZERO;
            BigDecimal difInicial = iniDebe.subtract(iniHaber);
            if (difInicial.signum() >= 0) {
                iniDeudor = difInicial;
            } else {
                iniAcreedor = difInicial.abs();
            }

            BigDecimal finDeudor = BigDecimal.ZERO;
            BigDecimal finAcreedor = BigDecimal.ZERO;
            BigDecimal difFinal = iniDebe.add(movDebe).subtract(iniHaber.add(movHaber));
            if (difFinal.signum() >= 0) {
                finDeudor = difFinal;
            } else {
                finAcreedor = difFinal.abs();
            }

            renglones.add(new RenglonBalancePruebaDto(
                    cuenta.getId(),
                    cuenta.getCodigo(),
                    cuenta.getNombre(),
                    cuenta.getTipo(),
                    cuenta.getNaturaleza(),
                    iniDeudor,
                    iniAcreedor,
                    movDebe,
                    movHaber,
                    finDeudor,
                    finAcreedor));

            totalIniDeudor = totalIniDeudor.add(iniDeudor);
            totalIniAcreedor = totalIniAcreedor.add(iniAcreedor);
            totalMovDebe = totalMovDebe.add(movDebe);
            totalMovHaber = totalMovHaber.add(movHaber);
            totalFinDeudor = totalFinDeudor.add(finDeudor);
            totalFinAcreedor = totalFinAcreedor.add(finAcreedor);
        }

        boolean cuadrado = totalIniDeudor.compareTo(totalIniAcreedor) == 0
                && totalMovDebe.compareTo(totalMovHaber) == 0
                && totalFinDeudor.compareTo(totalFinAcreedor) == 0;

        return new BalancePruebaDto(
                fechaDesde,
                fechaHasta,
                renglones,
                totalIniDeudor,
                totalIniAcreedor,
                totalMovDebe,
                totalMovHaber,
                totalFinDeudor,
                totalFinAcreedor,
                cuadrado);
    }

    private OrigenAsiento parsearOrigen(String origenTipo) {
        try {
            return OrigenAsiento.valueOf(origenTipo.trim());
        } catch (IllegalArgumentException ex) {
            validador.exigir(false, "origenTipo", "Tipo de origen contable inválido: " + origenTipo);
            return null;
        }
    }

    private static BigDecimal calcularSaldoNeto(Naturaleza naturaleza, BigDecimal debe, BigDecimal haber) {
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
