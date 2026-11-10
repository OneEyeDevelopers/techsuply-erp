package com.techsupply.erp.maestra.negocio;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.crud.AbstractCrudService;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.maestra.api.ProveedorDto;
import com.techsupply.erp.maestra.api.ProveedorInputDto;
import com.techsupply.erp.maestra.datos.ProveedorRepository;
import com.techsupply.erp.maestra.dominio.Proveedor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProveedorService extends AbstractCrudService<Proveedor, ProveedorDto, Long> {

    private final ProveedorRepository repositorio;

    public ProveedorService(ProveedorRepository repositorio, ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        super(repositorio, validador, auditoria);
        this.repositorio = repositorio;
    }

    public ResultadoPaginado<ProveedorDto> listar(int page, int size) {
        Page<ProveedorDto> resultado = repositorio.findAll(PageRequest.of(page, size)).map(this::toDto);
        return ResultadoPaginado.de(resultado);
    }

    @Transactional
    public ProveedorDto crear(ProveedorInputDto dto) {
        return toDto(repositorio.save(new Proveedor(dto.nombre(), dto.diasCredito())));
    }

    @Transactional
    public ProveedorDto actualizar(Long id, ProveedorInputDto dto) {
        Proveedor entidad = repositorio.findById(id).orElseThrow();
        entidad.actualizarDatos(dto.nombre(), dto.diasCredito());
        return toDto(repositorio.save(entidad));
    }

    @Override
    protected ProveedorDto toDto(Proveedor entidad) {
        return new ProveedorDto(entidad.getId(), entidad.getNombre(), entidad.getIdentificadorFiscal(),
                entidad.getContacto(), entidad.getTelefono(), entidad.getCorreo(), entidad.getDireccion(),
                entidad.getDiasCredito(), entidad.isActivo());
    }

    @Override
    protected Proveedor fromDto(ProveedorDto dto) {
        return new Proveedor(dto.nombre(), dto.diasCredito());
    }

    @Override
    protected Proveedor actualizarEntidad(Proveedor entidad, ProveedorDto dto) {
        return fromDto(dto);
    }

    @Override
    protected void marcarBaja(Proveedor entidad) {
        entidad.darDeBaja();
    }
}
