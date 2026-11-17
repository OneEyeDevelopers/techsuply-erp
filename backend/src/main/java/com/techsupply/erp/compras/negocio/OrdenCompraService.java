package com.techsupply.erp.compras.negocio;

import com.techsupply.erp.compras.api.ComprasApi;
import com.techsupply.erp.compras.datos.OrdenCompraRepository;
import com.techsupply.erp.compras.datos.RequisicionRepository;
import com.techsupply.erp.compras.dominio.OrdenCompra;
import com.techsupply.erp.compras.dominio.DetalleOC;
import com.techsupply.erp.compras.rest.DetalleOCInputDto;
import com.techsupply.erp.compras.rest.OrdenCompraInputDto;
import com.techsupply.erp.compras.rest.OrdenCompraRespuesta;
import com.techsupply.erp.compras.rest.OrdenCompraMapper;
import com.techsupply.erp.compras.rest.RecepcionDetalleInputDto;
import com.techsupply.erp.compras.rest.RecepcionInputDto;
import com.techsupply.erp.compras.rest.RecepcionRespuesta;
import com.techsupply.erp.compras.datos.CuentaPorPagarRepository;
import com.techsupply.erp.compras.datos.RecepcionRepository;
import com.techsupply.erp.compras.dominio.CuentaPorPagar;
import com.techsupply.erp.compras.dominio.DetalleRecepcion;
import com.techsupply.erp.compras.dominio.EstadoCalidad;
import com.techsupply.erp.compras.dominio.Recepcion;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.inventario.datos.ExistenciaRepository;
import com.techsupply.erp.inventario.datos.MovimientoInventarioRepository;
import com.techsupply.erp.inventario.dominio.Existencia;
import com.techsupply.erp.inventario.dominio.MotivoMovimiento;
import com.techsupply.erp.inventario.dominio.MovimientoInventario;
import com.techsupply.erp.inventario.dominio.TipoMovimiento;
import com.techsupply.erp.maestra.datos.AlmacenRepository;
import com.techsupply.erp.maestra.datos.ProductoRepository;
import com.techsupply.erp.maestra.datos.ProveedorRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class OrdenCompraService implements ComprasApi {

    private final OrdenCompraRepository ordenCompraRepository;
    private final RequisicionRepository requisicionRepository;
    private final ReglasOrdenCompra reglas;
    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;
    private final OrdenCompraMapper mapper;
    private final RecepcionRepository recepcionRepository;
    private final AlmacenRepository almacenRepository;
    private final ExistenciaRepository existenciaRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final CuentaPorPagarRepository cuentaPorPagarRepository;

    public OrdenCompraService(OrdenCompraRepository ordenCompraRepository,
            RequisicionRepository requisicionRepository, ReglasOrdenCompra reglas,
            ProductoRepository productoRepository, ProveedorRepository proveedorRepository,
            OrdenCompraMapper mapper, RecepcionRepository recepcionRepository,
            AlmacenRepository almacenRepository, ExistenciaRepository existenciaRepository,
            MovimientoInventarioRepository movimientoRepository,
            CuentaPorPagarRepository cuentaPorPagarRepository) {
        this.ordenCompraRepository = ordenCompraRepository;
        this.requisicionRepository = requisicionRepository;
        this.reglas = reglas;
        this.productoRepository = productoRepository;
        this.proveedorRepository = proveedorRepository;
        this.mapper = mapper;
        this.recepcionRepository = recepcionRepository;
        this.almacenRepository = almacenRepository;
        this.existenciaRepository = existenciaRepository;
        this.movimientoRepository = movimientoRepository;
        this.cuentaPorPagarRepository = cuentaPorPagarRepository;
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<OrdenCompraRespuesta> listar(int page, int size) {
        return ResultadoPaginado.de(
                ordenCompraRepository.findAll(PageRequest.of(page, size)).map(mapper::aResumen));
    }

    @Transactional(readOnly = true)
    public OrdenCompraRespuesta obtener(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id de orden de compra es obligatorio");
        }
        return mapper.aRespuesta(ordenCompraRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe la orden de compra " + id)));
    }

    @Transactional
    public OrdenCompraRespuesta crear(OrdenCompraInputDto input) {
        if (input == null || input.detalles() == null || input.detalles().isEmpty()) {
            throw new IllegalArgumentException("La orden debe contener al menos un detalle");
        }
        proveedorRepository.findById(input.proveedorId()).orElseThrow(() ->
                new EntityNotFoundException("No existe el proveedor " + input.proveedorId()));
        OrdenCompra orden = new OrdenCompra("OC-" + UUID.randomUUID(), input.proveedorId());
        for (DetalleOCInputDto detalleInput : input.detalles()) {
            var producto = productoRepository.findById(detalleInput.productoId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "No existe el producto " + detalleInput.productoId()));
            orden.agregarDetalle(new DetalleOC(producto, detalleInput.cantidad(),
                    detalleInput.precioUnitario(), producto.getTasaIva()));
        }
        orden.enviar();
        return mapper.aRespuesta(ordenCompraRepository.save(orden));
    }

    @Override
    @Transactional
    public OrdenCompra crearDesdeRequisicion(Long requisicionId) {
        if (requisicionId == null) {
            throw new IllegalArgumentException("El id de requisición es obligatorio");
        }
        OrdenCompra orden = requisicionRepository.findById(requisicionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe la requisición " + requisicionId))
                .convertirEnOrden();
        return ordenCompraRepository.save(orden);
    }

    @Override
    @Transactional
    public OrdenCompra emitir(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id de orden de compra es obligatorio");
        }
        OrdenCompra orden = ordenCompraRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe la orden de compra " + id));
        reglas.validarEmision(orden);
        orden.emitir();
        return ordenCompraRepository.save(orden);
    }

    @Transactional
    public OrdenCompraRespuesta emitirComoRespuesta(Long id) {
        return mapper.aRespuesta(emitir(id));
    }

    @Transactional(readOnly = true)
    public List<RecepcionRespuesta> listarRecepciones(Long ordenId) {
        if (ordenId == null) {
            throw new IllegalArgumentException("El id de orden de compra es obligatorio");
        }
        if (!ordenCompraRepository.existsById(ordenId)) {
            throw new EntityNotFoundException("No existe la orden de compra " + ordenId);
        }
        return recepcionRepository.findAllByOrdenCompra_Id(ordenId).stream()
                .map(this::aRecepcionRespuesta)
                .toList();
    }

    private RecepcionRespuesta aRecepcionRespuesta(Recepcion recepcion) {
        BigDecimal montoTotal = recepcion.getDetalles().stream()
                .map(detalle -> detalle.getDetalleOC().subtotal(detalle.getCantidad())
                        .add(detalle.getDetalleOC().importeIva(detalle.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new RecepcionRespuesta(recepcion.getId(), recepcion.getOrdenCompra().getId(),
                recepcion.getAlmacen().getId(), recepcion.getFecha(), recepcion.getEstado(),
                montoTotal);
    }

    @Transactional
    public RecepcionRespuesta recibir(Long ordenId, RecepcionInputDto input) {
        if (ordenId == null) {
            throw new IllegalArgumentException("El id de orden de compra es obligatorio");
        }
        if (input == null || input.almacenId() == null || input.detalles() == null
                || input.detalles().isEmpty()) {
            throw new IllegalArgumentException("Los datos de recepción son obligatorios");
        }

        OrdenCompra orden = ordenCompraRepository.findById(ordenId).orElseThrow(() ->
                new EntityNotFoundException("No existe la orden de compra " + ordenId));
        if (orden.getEstado() == com.techsupply.erp.compras.dominio.EstadoOrdenCompra.CANCELADA
                || orden.getEstado() == com.techsupply.erp.compras.dominio.EstadoOrdenCompra.RECIBIDA) {
            throw new IllegalStateException("La orden de compra no admite nuevas recepciones");
        }
        var almacen = almacenRepository.findById(input.almacenId()).orElseThrow(() ->
                new EntityNotFoundException("No existe el almacén " + input.almacenId()));
        var proveedor = proveedorRepository.findById(orden.getProveedorId()).orElseThrow(() ->
                new EntityNotFoundException("No existe el proveedor " + orden.getProveedorId()));

        Map<Long, DetalleOC> detallesPorId = new HashMap<>();
        orden.getDetalles().forEach(detalle -> detallesPorId.put(detalle.getId(), detalle));
        Map<Long, Integer> cantidades = new HashMap<>();
        for (RecepcionDetalleInputDto detalleInput : input.detalles()) {
            if (detalleInput == null || detalleInput.detalleOcId() == null
                    || detalleInput.cantidadRecibida() <= 0) {
                throw new IllegalArgumentException("Cada detalle debe tener un id y una cantidad positiva");
            }
            if (cantidades.put(detalleInput.detalleOcId(), detalleInput.cantidadRecibida()) != null) {
                throw new IllegalArgumentException("No se puede repetir un detalle de orden");
            }
            DetalleOC detalle = detallesPorId.get(detalleInput.detalleOcId());
            if (detalle == null) {
                throw new EntityNotFoundException(
                        "El detalle no pertenece a la orden " + detalleInput.detalleOcId());
            }
            if (detalleInput.cantidadRecibida() > detalle.cantidadPendiente()) {
                throw new IllegalArgumentException("La cantidad recibida supera la cantidad pendiente");
            }
        }

        Recepcion recepcion = new Recepcion("REC-" + UUID.randomUUID(), orden, almacen, 1L);
        BigDecimal montoTotal = BigDecimal.ZERO;
        for (RecepcionDetalleInputDto detalleInput : input.detalles()) {
            DetalleOC detalleOC = detallesPorId.get(detalleInput.detalleOcId());
            int cantidad = detalleInput.cantidadRecibida();
            DetalleRecepcion detalleRecepcion = new DetalleRecepcion(detalleOC, cantidad,
                    detalleOC.getPrecioUnitario(), EstadoCalidad.ACEPTADA, null);
            recepcion.agregarDetalle(detalleRecepcion);
            montoTotal = montoTotal.add(detalleOC.subtotal(cantidad)
                    .add(detalleOC.importeIva(cantidad)));
        }
        orden.agregarRecepcion(recepcion);
        recepcionRepository.saveAndFlush(recepcion);

        for (RecepcionDetalleInputDto detalleInput : input.detalles()) {
            DetalleOC detalleOC = detallesPorId.get(detalleInput.detalleOcId());
            var producto = productoRepository.findById(detalleOC.getProducto().getId()).orElseThrow(() ->
                    new EntityNotFoundException("No existe el producto " + detalleOC.getProducto().getId()));
            Existencia existencia = existenciaRepository.findByProductoAndAlmacen(producto, almacen)
                    .orElseGet(() -> new Existencia(producto, almacen, 0, BigDecimal.ZERO));
            existencia.registrarEntrada(detalleInput.cantidadRecibida(), detalleOC.getPrecioUnitario());
            existenciaRepository.save(existencia);
            movimientoRepository.save(new MovimientoInventario(producto.getId(), almacen.getId(),
                    TipoMovimiento.ENTRADA, MotivoMovimiento.COMPRA, detalleInput.cantidadRecibida(),
                    detalleOC.getPrecioUnitario(), Instant.now(), existencia, recepcion.getId(),
                    null, null, null, 1L));
        }

        cuentaPorPagarRepository.save(new CuentaPorPagar(montoTotal, LocalDate.now(),
                LocalDate.now().plusDays(proveedor.getDiasCredito()), recepcion));
        orden.actualizarEstadoRecepcion();
        ordenCompraRepository.save(orden);
        return new RecepcionRespuesta(recepcion.getId(), orden.getId(), almacen.getId(),
                Instant.now(), recepcion.getEstado(), montoTotal);
    }
}
