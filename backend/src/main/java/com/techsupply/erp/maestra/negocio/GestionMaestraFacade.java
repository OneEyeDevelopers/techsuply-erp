package com.techsupply.erp.maestra.negocio;

import com.techsupply.erp.maestra.api.AlmacenDto;
import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.maestra.api.EmpleadoDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.HistorialPrecioDto;
import com.techsupply.erp.maestra.api.ProductoDto;
import com.techsupply.erp.maestra.api.ProveedorDto;
import com.techsupply.erp.maestra.datos.AlmacenRepository;
import com.techsupply.erp.maestra.datos.ClienteRepository;
import com.techsupply.erp.maestra.datos.DepartamentoRepository;
import com.techsupply.erp.maestra.datos.HistorialPrecioProveedorRepository;
import com.techsupply.erp.maestra.datos.ProductoRepository;
import com.techsupply.erp.maestra.datos.ProveedorRepository;
import com.techsupply.erp.maestra.dominio.Departamento;
import com.techsupply.erp.maestra.dominio.HistorialPrecioProveedor;
import com.techsupply.erp.maestra.dominio.Producto;
import com.techsupply.erp.maestra.dominio.Proveedor;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GestionMaestraFacade implements GestionMaestraApi {

    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;
    private final AlmacenRepository almacenRepository;
    private final DepartamentoRepository departamentoRepository;
    private final HistorialPrecioProveedorRepository historialPrecioRepository;
    private final ClienteRepository clienteRepository;

    public GestionMaestraFacade(ProductoRepository productoRepository,
            ProveedorRepository proveedorRepository,
            AlmacenRepository almacenRepository,
            DepartamentoRepository departamentoRepository,
            HistorialPrecioProveedorRepository historialPrecioRepository,
            ClienteRepository clienteRepository) {
        this.productoRepository = productoRepository;
        this.proveedorRepository = proveedorRepository;
        this.almacenRepository = almacenRepository;
        this.departamentoRepository = departamentoRepository;
        this.historialPrecioRepository = historialPrecioRepository;
        this.clienteRepository = clienteRepository;
    }

    @Override
    public ProductoDto consultarProducto(Long productoId) {
        var producto = productoRepository.findById(productoId).orElseThrow(() ->
                new EntityNotFoundException("No existe el producto " + productoId));
        return aDto(producto);
    }

    @Override
    public List<ProductoDto> consultarProductos(List<Long> productoIds) {
        if (productoIds == null || productoIds.isEmpty()) {
            return List.of();
        }
        return productoRepository.findAllById(productoIds).stream()
                .map(GestionMaestraFacade::aDto)
                .toList();
    }

    @Override
    public List<Long> buscarIdsProducto(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        String termino = texto.trim();
        return productoRepository
                .findAllBySkuContainingIgnoreCaseOrDescripcionContainingIgnoreCase(termino, termino)
                .stream()
                .map(Producto::getId)
                .toList();
    }

    @Override
    public ProveedorDto consultarProveedor(Long proveedorId) {
        var proveedor = proveedorRepository.findById(proveedorId).orElseThrow(() ->
                new EntityNotFoundException("No existe el proveedor " + proveedorId));
        return new ProveedorDto(proveedor.getId(), proveedor.getNombre(),
                proveedor.getIdentificadorFiscal(), proveedor.getContacto(),
                proveedor.getTelefono(), proveedor.getCorreo(), proveedor.getDireccion(),
                proveedor.getDiasCredito(), proveedor.isActivo());
    }

    @Override
    public AlmacenDto consultarAlmacen(Long almacenId) {
        var almacen = almacenRepository.findById(almacenId).orElseThrow(() ->
                new EntityNotFoundException("No existe el almacén " + almacenId));
        return new AlmacenDto(almacen.getId(), almacen.getCodigo(), almacen.getNombre(),
                almacen.getUbicacion(), almacen.getCapacidad(), almacen.isActivo());
    }

    @Override
    public List<AlmacenDto> consultarAlmacenes(List<Long> almacenIds) {
        if (almacenIds == null || almacenIds.isEmpty()) {
            return List.of();
        }
        return almacenRepository.findAllById(almacenIds).stream()
                .map(almacen -> new AlmacenDto(almacen.getId(), almacen.getCodigo(),
                        almacen.getNombre(), almacen.getUbicacion(),
                        almacen.getCapacidad(), almacen.isActivo()))
                .toList();
    }

    @Override
    public Long consultarDepartamentoPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de departamento es obligatorio");
        }
        return departamentoRepository.findByCodigo(codigo)
                .map(Departamento::getId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe el departamento " + codigo));
    }

    @Override
    public ClienteDto consultarCliente(Long clienteId) {
        if (clienteId == null) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        var cliente = clienteRepository.findById(clienteId).orElseThrow(() ->
                new EntityNotFoundException("No existe el cliente " + clienteId));
        return new ClienteDto(cliente.getId(), cliente.getNombre(),
                cliente.getIdentificadorFiscal(), cliente.getContacto(),
                cliente.getTelefono(), cliente.getCorreo(), cliente.getDireccion(),
                cliente.getLimiteCredito(), cliente.getPlazoCreditoDias(), cliente.isActivo());
    }

    @Override
    public EmpleadoDto consultarEmpleado(Long empleadoId) {
        throw new UnsupportedOperationException("Consulta de empleados no disponible");
    }

    @Override
    @Transactional
    public void registrarPrecio(Long proveedorId, Long productoId, BigDecimal precio,
            Long ordenCompraId) {
        if (proveedorId == null || productoId == null) {
            throw new IllegalArgumentException("Proveedor y producto son obligatorios");
        }
        if (precio == null || precio.signum() < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        Proveedor proveedor = proveedorRepository.findById(proveedorId).orElseThrow(() ->
                new EntityNotFoundException("No existe el proveedor " + proveedorId));
        Producto producto = productoRepository.findById(productoId).orElseThrow(() ->
                new EntityNotFoundException("No existe el producto " + productoId));
        historialPrecioRepository.save(
                new HistorialPrecioProveedor(proveedor, producto, precio, Instant.now(),
                        ordenCompraId));
    }

    @Override
    public List<HistorialPrecioDto> historialPrecios(Long proveedorId) {
        if (proveedorId == null) {
            throw new IllegalArgumentException("El proveedor es obligatorio");
        }
        if (!proveedorRepository.existsById(proveedorId)) {
            throw new EntityNotFoundException("No existe el proveedor " + proveedorId);
        }
        return historialPrecioRepository.findByProveedor_IdOrderByFechaDesc(proveedorId)
                .stream()
                .map(registro -> new HistorialPrecioDto(registro.getId(),
                        registro.getProveedor().getId(), registro.getProducto().getId(),
                        registro.getProducto().getSku(), registro.getPrecio(),
                        registro.getFecha()))
                .toList();
    }

    private static ProductoDto aDto(Producto producto) {
        return new ProductoDto(producto.getId(), producto.getSku(), producto.getDescripcion(),
                producto.getUnidadMedida(), producto.getPrecio(), producto.getTasaIva(),
                producto.getLineaProducto() == null ? null : producto.getLineaProducto().getId(),
                producto.getProveedorPrincipal() == null ? null
                        : producto.getProveedorPrincipal().getId(),
                producto.getUmbralMinimo(), producto.getCantidadReorden(),
                producto.getStockSeguridad(), producto.getCodigoAnterior(),
                producto.isActivo());
    }
}
