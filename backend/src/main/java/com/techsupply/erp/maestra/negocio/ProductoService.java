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
        Producto entidad = repositorio.save(fromInputDto(dto));
        return toDto(entidad);
    }

    @Transactional
    public ProductoDto actualizar(Long id, ProductoInputDto dto) {
        Producto entidad = repositorio.findById(id).orElseThrow();
        entidad.actualizarDatos(dto.sku(), dto.descripcion(), dto.unidadMedida(), dto.precio(),
                dto.tasaIva(), new LineaProducto(dto.lineaProductoId()));
        return toDto(repositorio.save(entidad));
    }

    @Override
    protected ProductoDto toDto(Producto entidad) {
        return new ProductoDto(entidad.getId(), entidad.getSku(), entidad.getDescripcion(),
                entidad.getUnidadMedida(), entidad.getPrecio(), entidad.getTasaIva(),
                entidad.isActivo());
    }

    @Override
    protected Producto fromDto(ProductoDto dto) {
        throw new UnsupportedOperationException(
                "La creación de productos requiere un ProductoInputDto con su línea de producto");
    }

    private Producto fromInputDto(ProductoInputDto dto) {
        return new Producto(dto.sku(), dto.descripcion(), dto.unidadMedida(), dto.precio(),
                dto.tasaIva(), new LineaProducto(dto.lineaProductoId()));
    }

    @Override
    protected Producto actualizarEntidad(Producto entidad, ProductoDto dto) {
        throw new UnsupportedOperationException(
                "La actualización de productos requiere un ProductoInputDto con su línea de producto");
    }

    @Override
    protected void marcarBaja(Producto entidad) {
        entidad.darDeBaja();
    }
}
