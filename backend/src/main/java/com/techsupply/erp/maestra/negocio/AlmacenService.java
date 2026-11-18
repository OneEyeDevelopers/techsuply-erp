package com.techsupply.erp.maestra.negocio;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.crud.AbstractCrudService;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.maestra.api.AlmacenDto;
import com.techsupply.erp.maestra.api.AlmacenInputDto;
import com.techsupply.erp.maestra.datos.AlmacenRepository;
import com.techsupply.erp.maestra.dominio.Almacen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;

@Service
public class AlmacenService extends AbstractCrudService<Almacen, AlmacenDto, Long> {

    private final AlmacenRepository repositorio;

    public AlmacenService(AlmacenRepository repositorio, ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        super(repositorio, validador, auditoria);
        this.repositorio = repositorio;
    }

    public ResultadoPaginado<AlmacenDto> listar(int page, int size) {
        Page<AlmacenDto> resultado = repositorio.findAll(PageRequest.of(page, size)).map(this::toDto);
        return ResultadoPaginado.de(resultado);
    }

    @Transactional
    public AlmacenDto crear(AlmacenInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        AlmacenDto entrada = new AlmacenDto(null, dto.codigo(), dto.nombre(),
                dto.ubicacion(), dto.capacidad(), true);
        return super.crear(entrada);
    }

    @Transactional
    public AlmacenDto actualizar(Long id, AlmacenInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        AlmacenDto entrada = new AlmacenDto(id, dto.codigo(), dto.nombre(),
                dto.ubicacion(), dto.capacidad(), true);
        return super.actualizar(id, entrada);
    }

    public ResultadoPaginado<AlmacenDto> buscar(FiltroBusqueda filtro) {
        return super.buscar(filtro, "codigo", "nombre", "ubicacion");
    }

    @Override
    protected AlmacenDto toDto(Almacen entidad) {
        return new AlmacenDto(entidad.getId(), entidad.getCodigo(), entidad.getNombre(),
                entidad.getUbicacion(), entidad.getCapacidad(), entidad.isActivo());
    }

    @Override
    protected Almacen fromDto(AlmacenDto dto) {
        Almacen almacen = new Almacen(dto.codigo(), dto.nombre(), dto.capacidad());
        almacen.actualizarDatos(dto.codigo(), dto.nombre(), dto.ubicacion(), dto.capacidad());
        return almacen;
    }

    @Override
    protected Almacen actualizarEntidad(Almacen entidad, AlmacenDto dto) {
        entidad.actualizarDatos(dto.codigo(), dto.nombre(), dto.ubicacion(), dto.capacidad());
        return entidad;
    }

    @Override
    protected void marcarBaja(Almacen entidad) {
        entidad.darDeBaja();
    }
}
