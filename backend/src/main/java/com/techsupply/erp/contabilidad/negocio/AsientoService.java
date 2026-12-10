package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.contabilidad.api.AsientoDto;
import com.techsupply.erp.contabilidad.api.AsientoManualInputDto;
import com.techsupply.erp.contabilidad.api.ContabilidadApi;
import com.techsupply.erp.contabilidad.api.PartidaDto;
import com.techsupply.erp.contabilidad.api.PartidaInputDto;
import com.techsupply.erp.contabilidad.datos.AsientoRepository;
import com.techsupply.erp.contabilidad.datos.CuentaContableRepository;
import com.techsupply.erp.contabilidad.datos.PeriodoContableRepository;
import com.techsupply.erp.contabilidad.datos.PresupuestoRepository;
import com.techsupply.erp.contabilidad.datos.ReferenciasContabilidad;
import com.techsupply.erp.contabilidad.dominio.Asiento;
import com.techsupply.erp.contabilidad.dominio.CuentaContable;
import com.techsupply.erp.contabilidad.dominio.OrigenAsiento;
import com.techsupply.erp.contabilidad.dominio.PartidaAsiento;
import com.techsupply.erp.contabilidad.dominio.PeriodoContable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AsientoService implements ContabilidadApi {

    public static final ZoneId ZONA_MEXICO = ZoneId.of("America/Mexico_City");

    private final AsientoRepository asientoRepository;
    private final CuentaContableRepository cuentaRepository;
    private final PeriodoContableRepository periodoRepository;
    private final PresupuestoRepository presupuestoRepository;
    private final ReferenciasContabilidad referencias;
    private final GeneradorSecuenciasService generadorSecuencias;
    private final ValidadorNegocio validador;
    private final ServicioAuditoria auditoria;

    public AsientoService(AsientoRepository asientoRepository,
            CuentaContableRepository cuentaRepository,
            PeriodoContableRepository periodoRepository,
            PresupuestoRepository presupuestoRepository,
            ReferenciasContabilidad referencias,
            GeneradorSecuenciasService generadorSecuencias,
            ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        this.asientoRepository = asientoRepository;
        this.cuentaRepository = cuentaRepository;
        this.periodoRepository = periodoRepository;
        this.presupuestoRepository = presupuestoRepository;
        this.referencias = referencias;
        this.generadorSecuencias = generadorSecuencias;
        this.validador = validador;
        this.auditoria = auditoria;
    }

    @Override
    @Transactional(readOnly = true)
    public PresupuestoDto consultarPresupuesto(Long departamentoId) {
        LocalDate hoy = LocalDate.now(ZONA_MEXICO);
        BigDecimal disponible = presupuestoRepository.sumarPresupuestoMes(
                departamentoId, hoy.getYear(), hoy.getMonthValue());
        return new PresupuestoDto(disponible, BigDecimal.ZERO);
    }

    @Transactional
    public AsientoDto registrarAsientoManual(AsientoManualInputDto input, Long usuarioId) {
        validador.exigir(input != null, "asiento", "Los datos del asiento manual son obligatorios");
        validador.exigir(input.fecha() != null, "fecha", "La fecha del asiento manual es obligatoria");
        Instant instante = input.fecha().atStartOfDay(ZONA_MEXICO).toInstant();
        return registrarAsiento(
                OrigenAsiento.MANUAL.name(),
                null,
                null,
                instante,
                input.descripcion(),
                usuarioId,
                input.partidas());
    }

    @Transactional
    public AsientoDto generarContraasiento(Long asientoId, String motivo, Long usuarioId) {
        if (asientoId == null) {
            throw new IllegalArgumentException("El identificador del asiento es obligatorio");
        }
        validador.exigir(usuarioId != null, "usuarioId",
                "El usuario responsable del contraasiento es obligatorio");

        Asiento original = asientoRepository.findById(asientoId)
                .orElseThrow(() -> new NoSuchElementException(
                        "No existe asiento contable con identificador " + asientoId));

        validador.exigir(original.getContraasientoDe() == null, "asientoId",
                "No se puede generar un contraasiento sobre otro contraasiento");
        validador.exigir(!asientoRepository.existsByContraasientoDe_Id(asientoId), "asientoId",
                "El asiento " + original.getNumero() + " ya tiene un contraasiento registrado");

        PeriodoContable periodo = original.getPeriodo();
        validador.exigir(periodo.admiteAsientos(), "periodo",
                String.format("El periodo contable %04d-%02d se encuentra cerrado",
                        periodo.getAnio(), periodo.getMes()));

        Asiento contraasiento = original.contraasiento();
        Asiento guardado = asientoRepository.save(contraasiento);
        AsientoDto dto = aDto(guardado);
        auditoria.registrar(guardado, null, dto, AccionAuditoria.CREAR);
        return dto;
    }

    @Override
    @Transactional
    public AsientoDto registrarAsiento(String origenTipo, Long origenId, String origenNumero,
            Instant fechaOcurrencia, String descripcion, Long usuarioId,
            List<PartidaInputDto> partidasInput) {
        validador.exigir(origenTipo != null && !origenTipo.isBlank(), "origenTipo",
                "El tipo de origen del asiento es obligatorio");
        validador.exigir(fechaOcurrencia != null, "fecha",
                "La fecha de ocurrencia del asiento es obligatoria");
        validador.exigir(descripcion != null && !descripcion.isBlank(), "descripcion",
                "La descripción del asiento es obligatoria");
        validador.exigir(usuarioId != null, "usuarioId",
                "El usuario responsable del asiento es obligatorio");
        validador.exigir(partidasInput != null && partidasInput.size() >= 2, "partidas",
                "Un asiento contable requiere al menos dos partidas");

        OrigenAsiento origen = parsearOrigen(origenTipo);
        if (origen == OrigenAsiento.MANUAL) {
            validador.exigir(origenId == null, "origenId",
                    "Un asiento manual no debe tener documento origen");
        } else {
            validador.exigir(origenId != null, "origenId",
                    "El identificador del documento origen es obligatorio");
            var existente = asientoRepository.findFirstByOrigenTipoAndOrigenId(origen, origenId);
            if (existente.isPresent()) {
                return aDto(existente.get());
            }
        }

        LocalDate fechaMexico = LocalDate.ofInstant(fechaOcurrencia, ZONA_MEXICO);
        PeriodoContable periodo = periodoRepository
                .findByAnioAndMes(fechaMexico.getYear(), fechaMexico.getMonthValue())
                .orElse(null);
        validador.exigir(periodo != null, "periodo",
                String.format("No existe periodo contable configurado para %04d-%02d",
                        fechaMexico.getYear(), fechaMexico.getMonthValue()));
        validador.exigir(periodo.admiteAsientos(), "periodo",
                String.format("El periodo contable %04d-%02d se encuentra cerrado",
                        periodo.getAnio(), periodo.getMes()));

        BigDecimal totalDebe = BigDecimal.ZERO;
        BigDecimal totalHaber = BigDecimal.ZERO;
        List<PartidaAsiento> partidas = new ArrayList<>();

        for (int i = 0; i < partidasInput.size(); i++) {
            PartidaInputDto item = partidasInput.get(i);
            validador.exigir(item != null && item.codigoCuenta() != null && !item.codigoCuenta().isBlank(),
                    "codigoCuenta", "El código de cuenta contable es obligatorio en la línea " + (i + 1));

            BigDecimal debe = item.debe() == null ? BigDecimal.ZERO : item.debe();
            BigDecimal haber = item.haber() == null ? BigDecimal.ZERO : item.haber();
            boolean soloDebe = debe.signum() > 0 && haber.signum() == 0;
            boolean soloHaber = haber.signum() > 0 && debe.signum() == 0;
            validador.exigir(soloDebe || soloHaber, "partidas",
                    "Cada partida debe tener exclusivamente debe o haber mayor a cero");

            CuentaContable cuenta = cuentaRepository.findByCodigo(item.codigoCuenta().trim()).orElse(null);
            validador.exigir(cuenta != null, "codigoCuenta",
                    "No existe la cuenta contable " + item.codigoCuenta());
            validador.exigir(cuenta.isActiva() && cuenta.esDetalle(), "codigoCuenta",
                    "La cuenta contable " + item.codigoCuenta() + " no está activa o no acepta movimientos");

            totalDebe = totalDebe.add(debe);
            totalHaber = totalHaber.add(haber);
            partidas.add(new PartidaAsiento(i + 1, cuenta, debe, haber));
        }

        validador.exigir(totalDebe.compareTo(totalHaber) == 0, "partidas",
                "El asiento contable está desbalanceado: debe=" + totalDebe + ", haber=" + totalHaber);

        String folio = generadorSecuencias.generarFolio("ASIENTO_CONTABLE", "AST");
        Asiento asiento = new Asiento(
                folio,
                fechaMexico,
                descripcion.trim(),
                origen,
                origenId,
                origenNumero,
                periodo,
                referencias.usuario(usuarioId),
                partidas);

        Asiento guardado = asientoRepository.save(asiento);
        AsientoDto dto = aDto(guardado);
        auditoria.registrar(guardado, null, dto, AccionAuditoria.CREAR);
        return dto;
    }

    private OrigenAsiento parsearOrigen(String origenTipo) {
        try {
            return OrigenAsiento.valueOf(origenTipo.trim());
        } catch (IllegalArgumentException ex) {
            validador.exigir(false, "origenTipo", "Tipo de origen contable inválido: " + origenTipo);
            return null;
        }
    }

    public AsientoDto aDto(Asiento asiento) {
        List<PartidaDto> lineas = asiento.getPartidas().stream()
                .map(p -> new PartidaDto(
                        p.getLinea(),
                        p.getCuenta().getId(),
                        p.getCuenta().getCodigo(),
                        p.getCuenta().getNombre(),
                        p.getDebe(),
                        p.getHaber()))
                .toList();
        PeriodoContable periodo = asiento.getPeriodo();
        String etiquetaPeriodo = String.format("%04d-%02d", periodo.getAnio(), periodo.getMes());
        return new AsientoDto(
                asiento.getId(),
                asiento.getNumero(),
                asiento.getFecha(),
                periodo.getId(),
                etiquetaPeriodo,
                asiento.getDescripcion(),
                asiento.getOrigenTipo().name(),
                asiento.getOrigenId(),
                asiento.getOrigenNumero(),
                asiento.getUsuario().getId(),
                lineas);
    }
}
