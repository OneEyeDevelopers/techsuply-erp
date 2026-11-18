package com.techsupply.erp.maestra.negocio;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.crud.AbstractCrudService;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.maestra.api.ProductoDto;
import com.techsupply.erp.maestra.api.ProductoInputDto;
import com.techsupply.erp.maestra.dominio.LineaProducto;
import com.techsupply.erp.maestra.datos.ProductoRepository;
import com.techsupply.erp.maestra.dominio.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;

@Service
public class ProductoService extends AbstractCrudService<Producto, ProductoDto, Long> {

    private final ProductoRepository repositorio;

    public ProductoService(ProductoRepository repositorio, ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        super(repositorio, validador, auditoria);
        this.repositorio = repositorio;
    }

    public ResultadoPaginado<ProductoDto> listar(int page, int size) {
        Page<ProductoDto> resultado = repositorio.findAll(PageRequest.of(page, size)).map(this::toDto);
        return ResultadoPaginado.de(resultado);
    }

    @Transactional
    public ProductoDto crear(ProductoInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        ProductoDto entrada = new ProductoDto(null, dto.sku(), dto.descripcion(),
                dto.unidadMedida(), dto.precio(), dto.tasaIva(),
                dto.lineaProductoId(), null, true);
        return super.crear(entrada);
    }

    @Transactional
    public ProductoDto actualizar(Long id, ProductoInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        ProductoDto entrada = new ProductoDto(id, dto.sku(), dto.descripcion(),
                dto.unidadMedida(), dto.precio(), dto.tasaIva(),
                dto.lineaProductoId(), null, true);
        return super.actualizar(id, entrada);
    }

    public ResultadoPaginado<ProductoDto> buscar(FiltroBusqueda filtro) {
        return super.buscar(filtro, "sku", "descripcion", "unidadMedida");
    }

    @Override
    protected ProductoDto toDto(Producto entidad) {
        return new ProductoDto(entidad.getId(), entidad.getSku(), entidad.getDescripcion(),
                entidad.getUnidadMedida(), entidad.getPrecio(), entidad.getTasaIva(),
                entidad.getLineaProducto() == null ? null : entidad.getLineaProducto().getId(),
                entidad.getProveedorPrincipal() == null ? null
                        : entidad.getProveedorPrincipal().getId(),
                entidad.isActivo());
    }

    @Override
    protected Producto fromDto(ProductoDto dto) {
        if (dto.lineaProductoId() == null) {
            throw new IllegalArgumentException("La línea de producto es obligatoria");
        }
        return new Producto(dto.sku(), dto.descripcion(), dto.unidadMedida(), dto.precio(),
                dto.tasaIva(), new LineaProducto(dto.lineaProductoId()));
    }

    private Producto fromInputDto(ProductoInputDto dto) {
        return new Producto(dto.sku(), dto.descripcion(), dto.unidadMedida(), dto.precio(),
                dto.tasaIva(), new LineaProducto(dto.lineaProductoId()));
    }

    @Override
    protected Producto actualizarEntidad(Producto entidad, ProductoDto dto) {
        if (dto.lineaProductoId() == null) {
            throw new IllegalArgumentException("La línea de producto es obligatoria");
        }
        entidad.actualizarDatos(dto.sku(), dto.descripcion(), dto.unidadMedida(), dto.precio(),
                dto.tasaIva(), new LineaProducto(dto.lineaProductoId()));
        return entidad;
    }

    @Override
    protected void marcarBaja(Producto entidad) {
        entidad.darDeBaja();
    }
}
