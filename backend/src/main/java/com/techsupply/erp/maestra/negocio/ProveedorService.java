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
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;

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
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        ProveedorDto entrada = new ProveedorDto(null, dto.nombre(), dto.identificadorFiscal(),
                dto.contacto(), dto.telefono(), dto.correo(), dto.direccion(),
                dto.diasCredito(), true);
        return super.crear(entrada);
    }

    @Transactional
    public ProveedorDto actualizar(Long id, ProveedorInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        ProveedorDto entrada = new ProveedorDto(id, dto.nombre(), dto.identificadorFiscal(),
                dto.contacto(), dto.telefono(), dto.correo(), dto.direccion(),
                dto.diasCredito(), true);
        return super.actualizar(id, entrada);
    }

    public ResultadoPaginado<ProveedorDto> buscar(FiltroBusqueda filtro) {
        return super.buscar(filtro, "nombre", "identificadorFiscal", "correo");
    }

    @Override
    protected ProveedorDto toDto(Proveedor entidad) {
        return new ProveedorDto(entidad.getId(), entidad.getNombre(), entidad.getIdentificadorFiscal(),
                entidad.getContacto(), entidad.getTelefono(), entidad.getCorreo(), entidad.getDireccion(),
                entidad.getDiasCredito(), entidad.isActivo());
    }

    @Override
    protected Proveedor fromDto(ProveedorDto dto) {
        Proveedor proveedor = new Proveedor(dto.nombre(), dto.diasCredito());
        proveedor.actualizarDatos(dto.nombre(), dto.identificadorFiscal(), dto.contacto(),
                dto.telefono(), dto.correo(), dto.direccion(), dto.diasCredito());
        return proveedor;
    }

    @Override
    protected Proveedor actualizarEntidad(Proveedor entidad, ProveedorDto dto) {
        entidad.actualizarDatos(dto.nombre(), dto.identificadorFiscal(), dto.contacto(),
                dto.telefono(), dto.correo(), dto.direccion(), dto.diasCredito());
        return entidad;
    }

    @Override
    protected void marcarBaja(Proveedor entidad) {
        entidad.darDeBaja();
    }
}
