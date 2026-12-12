package com.techsupply.erp.contabilidad.negocio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.contabilidad.api.CuentaContableDto;
import com.techsupply.erp.contabilidad.api.CuentaContableInputDto;
import com.techsupply.erp.contabilidad.datos.CuentaContableRepository;
import com.techsupply.erp.contabilidad.dominio.CuentaContable;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CuentaContableService {

    private final CuentaContableRepository cuentaRepository;
    private final ValidadorNegocio validador;
    private final ServicioAuditoria auditoria;

    public CuentaContableService(CuentaContableRepository cuentaRepository,
            ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        this.cuentaRepository = cuentaRepository;
        this.validador = validador;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public List<CuentaContableDto> listar(boolean soloActivas) {
        return cuentaRepository.findAllByOrderByCodigoAsc().stream()
                .filter(c -> !soloActivas || c.isActiva())
                .map(this::aDto)
                .toList();
    }

    @Transactional
    public CuentaContableDto crear(CuentaContableInputDto input) {
        validador.exigir(input != null, "cuenta", "Los datos de la cuenta contable son obligatorios");
        String codigo = input.codigo().trim();
        validador.exigir(cuentaRepository.findByCodigo(codigo).isEmpty(), "codigo",
                "Ya existe una cuenta contable con código " + codigo);

        CuentaContable padre = null;
        if (input.padreId() != null) {
            padre = cuentaRepository.findById(input.padreId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "No existe cuenta padre con identificador " + input.padreId()));
            validador.exigir(padre.isActiva(), "padreId",
                    "La cuenta padre debe estar activa");
            validador.exigir(input.nivel() > padre.getNivel(), "nivel",
                    "El nivel de la subcuenta debe ser mayor al de la cuenta padre");
        }

        CuentaContable nueva = new CuentaContable(
                codigo,
                input.nombre().trim(),
                input.tipo(),
                input.naturaleza(),
                input.nivel(),
                input.aceptaMovimientos(),
                padre);
        CuentaContable guardada = cuentaRepository.save(nueva);
        CuentaContableDto dto = aDto(guardada);
        auditoria.registrar(guardada, null, dto, AccionAuditoria.CREAR);
        return dto;
    }

    @Transactional
    public CuentaContableDto desactivar(Long cuentaId) {
        CuentaContable cuenta = buscar(cuentaId);
        validador.exigir(cuenta.isActiva(), "activa", "La cuenta contable ya se encuentra inactiva");
        CuentaContableDto anterior = aDto(cuenta);
        cuenta.desactivar();
        CuentaContable guardada = cuentaRepository.save(cuenta);
        CuentaContableDto nuevo = aDto(guardada);
        auditoria.registrar(guardada, anterior, nuevo, AccionAuditoria.BAJA_LOGICA);
        return nuevo;
    }

    private CuentaContable buscar(Long cuentaId) {
        if (cuentaId == null) {
            throw new IllegalArgumentException("El identificador de la cuenta contable es obligatorio");
        }
        return cuentaRepository.findById(cuentaId)
                .orElseThrow(() -> new NoSuchElementException(
                        "No existe cuenta contable con identificador " + cuentaId));
    }

    public CuentaContableDto aDto(CuentaContable c) {
        CuentaContable padre = c.getPadre();
        return new CuentaContableDto(
                c.getId(),
                c.getCodigo(),
                c.getNombre(),
                c.getTipo(),
                c.getNaturaleza(),
                c.getNivel(),
                c.esDetalle(),
                c.isActiva(),
                padre == null ? null : padre.getId(),
                padre == null ? null : padre.getCodigo());
    }
}
