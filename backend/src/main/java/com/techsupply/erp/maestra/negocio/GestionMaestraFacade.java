package com.techsupply.erp.maestra.negocio;

import com.techsupply.erp.maestra.api.AlmacenDto;
import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.maestra.api.EmpleadoDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProveedorDto;
import com.techsupply.erp.maestra.api.ProductoDto;
import com.techsupply.erp.maestra.datos.AlmacenRepository;
import com.techsupply.erp.maestra.datos.DepartamentoRepository;
import com.techsupply.erp.maestra.datos.ProductoRepository;
import com.techsupply.erp.maestra.datos.ProveedorRepository;
import com.techsupply.erp.maestra.dominio.Departamento;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class GestionMaestraFacade implements GestionMaestraApi {

    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;
    private final AlmacenRepository almacenRepository;
    private final DepartamentoRepository departamentoRepository;

    public GestionMaestraFacade(ProductoRepository productoRepository,
            ProveedorRepository proveedorRepository,
            AlmacenRepository almacenRepository,
            DepartamentoRepository departamentoRepository) {
        this.productoRepository = productoRepository;
        this.proveedorRepository = proveedorRepository;
        this.almacenRepository = almacenRepository;
        this.departamentoRepository = departamentoRepository;
    }

    @Override
    public ProductoDto consultarProducto(Long productoId) {
        var producto = productoRepository.findById(productoId).orElseThrow(() ->
                new EntityNotFoundException("No existe el producto " + productoId));
        return new ProductoDto(producto.getId(), producto.getSku(), producto.getDescripcion(),
                producto.getUnidadMedida(), producto.getPrecio(), producto.getTasaIva(),
                producto.getLineaProducto().getId(),
                producto.getProveedorPrincipal() == null ? null
                        : producto.getProveedorPrincipal().getId(),
                producto.isActivo());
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
        throw new UnsupportedOperationException("Consulta de clientes no disponible");
    }

    @Override
    public EmpleadoDto consultarEmpleado(Long empleadoId) {
        throw new UnsupportedOperationException("Consulta de empleados no disponible");
    }

    @Override
    public void registrarPrecio(Long proveedorId, Long productoId, BigDecimal precio) {
        throw new UnsupportedOperationException("Registro de precio no disponible");
    }
}
