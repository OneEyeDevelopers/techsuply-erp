package com.techsupply.erp.maestra.negocio;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.crud.AbstractCrudService;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.maestra.api.LineaProductoDto;
import com.techsupply.erp.maestra.api.LineaProductoInputDto;
import com.techsupply.erp.maestra.datos.DepartamentoRepository;
import com.techsupply.erp.maestra.datos.LineaProductoRepository;
import com.techsupply.erp.maestra.dominio.Departamento;
import com.techsupply.erp.maestra.dominio.LineaProducto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LineaProductoService extends AbstractCrudService<LineaProducto, LineaProductoDto, Long> {

    private final LineaProductoRepository repositorio;
    private final DepartamentoRepository departamentoRepository;

    public LineaProductoService(LineaProductoRepository repositorio,
            DepartamentoRepository departamentoRepository,
            ValidadorNegocio validador, ServicioAuditoria auditoria) {
        super(repositorio, validador, auditoria);
        this.repositorio = repositorio;
        this.departamentoRepository = departamentoRepository;
    }

    @Transactional
    public LineaProductoDto crear(LineaProductoInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        return super.crear(new LineaProductoDto(null, dto.codigo(), dto.nombre(),
                dto.nivel(), dto.prefijoSku(), dto.lineaPadreId(), dto.departamentoId(), true));
    }

    @Transactional
    public LineaProductoDto actualizar(Long id, LineaProductoInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        return super.actualizar(id, new LineaProductoDto(id, dto.codigo(), dto.nombre(),
                dto.nivel(), dto.prefijoSku(), dto.lineaPadreId(), dto.departamentoId(), true));
    }

    public ResultadoPaginado<LineaProductoDto> buscar(FiltroBusqueda filtro) {
        return super.buscar(filtro, "codigo", "nombre");
    }

    @Override
    protected LineaProductoDto toDto(LineaProducto entidad) {
        return new LineaProductoDto(entidad.getId(), entidad.getCodigo(), entidad.getNombre(),
                entidad.getNivel(), entidad.getPrefijoSku(),
                entidad.getPadre() == null ? null : entidad.getPadre().getId(),
                entidad.getDepartamento() == null ? null : entidad.getDepartamento().getId(),
                entidad.isActivo());
    }

    @Override
    protected LineaProducto fromDto(LineaProductoDto dto) {
        return new LineaProducto(dto.codigo(), dto.nombre(), dto.nivel(), dto.prefijoSku(),
                resolverPadre(dto.lineaPadreId()), resolverDepartamento(dto.departamentoId()));
    }

    @Override
    protected LineaProducto actualizarEntidad(LineaProducto entidad, LineaProductoDto dto) {
        entidad.actualizarDatos(dto.codigo(), dto.nombre(), dto.nivel(), dto.prefijoSku(),
                resolverPadre(dto.lineaPadreId()), resolverDepartamento(dto.departamentoId()));
        return entidad;
    }

    @Override
    protected void marcarBaja(LineaProducto entidad) {
        entidad.darDeBaja();
    }

    private LineaProducto resolverPadre(Long lineaPadreId) {
        if (lineaPadreId == null) {
            return null;
        }
        return repositorio.findById(lineaPadreId).orElseThrow(() ->
                new EntityNotFoundException("No existe la línea padre " + lineaPadreId));
    }

    private Departamento resolverDepartamento(Long departamentoId) {
        if (departamentoId == null) {
            return null;
        }
        return departamentoRepository.findById(departamentoId).orElseThrow(() ->
                new EntityNotFoundException("No existe el departamento " + departamentoId));
    }
}
