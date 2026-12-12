package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.eventos.PeriodoCerrado;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.contabilidad.api.PeriodoContableDto;
import com.techsupply.erp.contabilidad.datos.PeriodoContableRepository;
import com.techsupply.erp.contabilidad.datos.ReferenciasContabilidad;
import com.techsupply.erp.contabilidad.dominio.EstadoPeriodo;
import com.techsupply.erp.contabilidad.dominio.PeriodoContable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PeriodoService {

    private final PeriodoContableRepository periodoRepository;
    private final ReferenciasContabilidad referencias;
    private final UsuarioActualService usuarioActual;
    private final ValidadorNegocio validador;
    private final ServicioAuditoria auditoria;
    private final PublicadorEventos publicadorEventos;

    public PeriodoService(PeriodoContableRepository periodoRepository,
            ReferenciasContabilidad referencias,
            UsuarioActualService usuarioActual,
            ValidadorNegocio validador,
            ServicioAuditoria auditoria,
            PublicadorEventos publicadorEventos) {
        this.periodoRepository = periodoRepository;
        this.referencias = referencias;
        this.usuarioActual = usuarioActual;
        this.validador = validador;
        this.auditoria = auditoria;
        this.publicadorEventos = publicadorEventos;
    }

    @Transactional(readOnly = true)
    public List<PeriodoContableDto> listar() {
        return periodoRepository.findAllByOrderByAnioDescMesDesc().stream()
                .map(this::aDto)
                .toList();
    }

    @Transactional
    public PeriodoContableDto cerrar(Long periodoId) {
        PeriodoContable periodo = buscar(periodoId);
        validador.exigir(periodo.getEstado() == EstadoPeriodo.ABIERTO, "estado",
                "Solo se puede cerrar un periodo en estado ABIERTO");

        PeriodoContableDto anterior = aDto(periodo);
        Long usuarioId = usuarioActualOFallback();
        periodo.cerrar(referencias.usuario(usuarioId));

        PeriodoContable guardado = periodoRepository.save(periodo);
        PeriodoContableDto nuevo = aDto(guardado);
        auditoria.registrar(guardado, anterior, nuevo, AccionAuditoria.CIERRE_PERIODO);
        publicadorEventos.publicar(new PeriodoCerrado(
                guardado.getId(), guardado.getAnio(), guardado.getMes(), usuarioId));
        return nuevo;
    }

    @Transactional
    public PeriodoContableDto reabrir(Long periodoId, String motivo) {
        PeriodoContable periodo = buscar(periodoId);
        validador.exigir(periodo.getEstado() == EstadoPeriodo.CERRADO, "estado",
                "Solo se puede reabrir un periodo en estado CERRADO");
        validador.exigir(motivo != null && !motivo.isBlank(), "motivo",
                "El motivo es obligatorio para reabrir un periodo cerrado");

        PeriodoContableDto anterior = aDto(periodo);
        Long usuarioId = usuarioActualOFallback();
        String motivoLimpio = motivo.trim();
        periodo.reabrir(referencias.usuario(usuarioId), motivoLimpio);

        PeriodoContable guardado = periodoRepository.save(periodo);
        PeriodoContableDto nuevo = aDto(guardado);

        Map<String, Object> detalleAuditoria = new LinkedHashMap<>();
        detalleAuditoria.put("periodo", nuevo);
        detalleAuditoria.put("motivoReapertura", motivoLimpio);
        detalleAuditoria.put("reabiertoPorUsuarioId", usuarioId);
        auditoria.registrar(guardado, anterior, detalleAuditoria, AccionAuditoria.REAPERTURA_PERIODO);
        return nuevo;
    }

    private PeriodoContable buscar(Long periodoId) {
        if (periodoId == null) {
            throw new IllegalArgumentException("El identificador del periodo es obligatorio");
        }
        return periodoRepository.findById(periodoId)
                .orElseThrow(() -> new NoSuchElementException(
                        "No existe periodo contable con identificador " + periodoId));
    }

    private Long usuarioActualOFallback() {
        try {
            return usuarioActual.id();
        } catch (IllegalStateException ex) {
            return 1L;
        }
    }

    public PeriodoContableDto aDto(PeriodoContable periodo) {
        String etiqueta = String.format("%04d-%02d", periodo.getAnio(), periodo.getMes());
        Long cerradoPorId = periodo.getCerradoPor() == null ? null : periodo.getCerradoPor().getId();
        return new PeriodoContableDto(
                periodo.getId(),
                periodo.getAnio(),
                periodo.getMes(),
                etiqueta,
                periodo.getEstado(),
                cerradoPorId,
                periodo.getFechaCierre());
    }
}
