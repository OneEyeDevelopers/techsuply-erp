package com.techsupply.erp.maestra.negocio;

import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.crud.AbstractCrudService;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.maestra.api.ProductoDto;
import com.techsupply.erp.maestra.api.ProductoInputDto;
import com.techsupply.erp.maestra.datos.LineaProductoRepository;
import com.techsupply.erp.maestra.datos.ProductoRepository;
import com.techsupply.erp.maestra.datos.ProveedorRepository;
import com.techsupply.erp.maestra.dominio.LineaProducto;
import com.techsupply.erp.maestra.dominio.Producto;
import com.techsupply.erp.maestra.dominio.Proveedor;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService extends AbstractCrudService<Producto, ProductoDto, Long> {

    private final ProductoRepository repositorio;
    private final LineaProductoRepository lineaProductoRepository;
    private final ProveedorRepository proveedorRepository;
    private final GeneradorSecuenciasService generadorSecuencias;

    public ProductoService(ProductoRepository repositorio,
            LineaProductoRepository lineaProductoRepository,
            ProveedorRepository proveedorRepository,
            GeneradorSecuenciasService generadorSecuencias,
            ValidadorNegocio validador, ServicioAuditoria auditoria) {
        super(repositorio, validador, auditoria);
        this.repositorio = repositorio;
        this.lineaProductoRepository = lineaProductoRepository;
        this.proveedorRepository = proveedorRepository;
        this.generadorSecuencias = generadorSecuencias;
    }

    public ResultadoPaginado<ProductoDto> listar(int page, int size) {
        Page<ProductoDto> resultado = repositorio.findAll(PageRequest.of(page, size))
                .map(this::toDto);
        return ResultadoPaginado.de(resultado);
    }

    @Transactional
    public ProductoDto crear(ProductoInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        ProductoDto entrada = new ProductoDto(null, dto.sku(), dto.descripcion(),
                dto.unidadMedida(), dto.precio(), dto.tasaIva(), dto.lineaProductoId(),
                dto.proveedorPrincipalId(), dto.umbralMinimo(), dto.cantidadReorden(),
                dto.stockSeguridad(), dto.codigoAnterior(), true);
        return super.crear(entrada);
    }

    @Transactional
    public ProductoDto actualizar(Long id, ProductoInputDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El cuerpo es obligatorio");
        }
        ProductoDto entrada = new ProductoDto(id, dto.sku(), dto.descripcion(),
                dto.unidadMedida(), dto.precio(), dto.tasaIva(), dto.lineaProductoId(),
                dto.proveedorPrincipalId(), dto.umbralMinimo(), dto.cantidadReorden(),
                dto.stockSeguridad(), dto.codigoAnterior(), true);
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
                entidad.getUmbralMinimo(), entidad.getCantidadReorden(),
                entidad.getStockSeguridad(), entidad.getCodigoAnterior(), entidad.isActivo());
    }

    @Override
    protected Producto fromDto(ProductoDto dto) {
        LineaProducto linea = resolverLinea(dto.lineaProductoId());
        Proveedor proveedor = resolverProveedor(dto.proveedorPrincipalId());
        String sku = (dto.sku() == null || dto.sku().isBlank())
                ? generarSku(linea)
                : dto.sku().trim();
        return new Producto(sku, dto.descripcion(), dto.unidadMedida(), dto.precio(),
                dto.tasaIva(), linea, proveedor, dto.umbralMinimo(), dto.cantidadReorden(),
                dto.stockSeguridad(), dto.codigoAnterior());
    }

    @Override
    protected Producto actualizarEntidad(Producto entidad, ProductoDto dto) {
        entidad.actualizarDatos(dto.descripcion(), dto.unidadMedida(), dto.precio(),
                dto.tasaIva(), resolverLinea(dto.lineaProductoId()),
                resolverProveedor(dto.proveedorPrincipalId()), dto.umbralMinimo(),
                dto.cantidadReorden(), dto.stockSeguridad(), dto.codigoAnterior());
        return entidad;
    }

    @Override
    protected void marcarBaja(Producto entidad) {
        entidad.darDeBaja();
    }

    private LineaProducto resolverLinea(Long lineaProductoId) {
        if (lineaProductoId == null) {
            throw new IllegalArgumentException("La línea de producto es obligatoria");
        }
        return lineaProductoRepository.findById(lineaProductoId).orElseThrow(() ->
                new EntityNotFoundException("No existe la línea de producto " + lineaProductoId));
    }

    private Proveedor resolverProveedor(Long proveedorPrincipalId) {
        if (proveedorPrincipalId == null) {
            return null;
        }
        return proveedorRepository.findById(proveedorPrincipalId).orElseThrow(() ->
                new EntityNotFoundException("No existe el proveedor " + proveedorPrincipalId));
    }

    /**
     * RN-M01: el SKU tiene el formato <prefijo de línea>-<consecutivo de seis dígitos>
     * y lo asigna el sistema tomando el prefijo de la línea raíz.
     */
    private String generarSku(LineaProducto linea) {
        LineaProducto raiz = linea.raiz();
        String prefijo = raiz.getPrefijoSku();
        if (prefijo == null || prefijo.isBlank()) {
            throw new IllegalStateException("La línea raíz no tiene prefijo de SKU configurado");
        }
        return generadorSecuencias.generarFolio("SKU-" + prefijo, prefijo);
    }
}
