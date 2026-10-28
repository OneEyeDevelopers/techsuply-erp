package com.techsupply.erp.componentes.crud;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import jakarta.persistence.EntityNotFoundException;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public abstract class AbstractCrudService<E, D, ID> implements CrudService<D, ID> {

    private final JpaRepository<E, ID> repositorio;
    private final ValidadorNegocio validador;
    private final ServicioAuditoria auditoria;

    protected AbstractCrudService(JpaRepository<E, ID> repositorio, ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        this.repositorio = repositorio;
        this.validador = validador;
        this.auditoria = auditoria;
    }

    @Override
    @Transactional
    public D crear(D dto) {
        validar(dto);
        E entidad = repositorio.save(fromDto(dto));
        auditoria.registrar(entidad, null, entidad, AccionAuditoria.CREAR);
        return toDto(entidad);
    }

    @Override
    @Transactional(readOnly = true)
    public D obtenerPorId(ID id) {
        return toDto(repositorio.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe el registro " + id)));
    }

    @Override
    @Transactional
    public D actualizar(ID id, D dto) {
        validar(dto);
        E anterior = repositorio.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe el registro " + id));
        E actualizado = actualizarEntidad(anterior, dto);
        repositorio.save(actualizado);
        auditoria.registrar(actualizado, anterior, actualizado, AccionAuditoria.MODIFICAR);
        return toDto(actualizado);
    }

    @Override
    @Transactional
    public void bajaLogica(ID id) {
        E entidad = repositorio.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe el registro " + id));
        marcarBaja(entidad);
        repositorio.save(entidad);
        auditoria.registrar(entidad, entidad, entidad, AccionAuditoria.BAJA_LOGICA);
    }

    protected abstract D toDto(E entidad);
    protected abstract E fromDto(D dto);
    protected abstract E actualizarEntidad(E entidad, D dto);
    protected abstract void marcarBaja(E entidad);

    protected void validar(D dto) {
        validador.exigir(dto != null, "dto", "El cuerpo es obligatorio");
    }
}
