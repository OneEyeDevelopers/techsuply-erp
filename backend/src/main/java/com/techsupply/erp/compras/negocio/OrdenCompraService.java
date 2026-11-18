package com.techsupply.erp.compras.negocio;

import com.techsupply.erp.compras.api.ComprasApi;
import com.techsupply.erp.compras.datos.OrdenCompraRepository;
import com.techsupply.erp.compras.datos.RequisicionRepository;
import com.techsupply.erp.compras.dominio.OrdenCompra;
import com.techsupply.erp.compras.dominio.DetalleOC;
import com.techsupply.erp.compras.dominio.DetalleRequisicion;
import com.techsupply.erp.compras.dominio.EstadoRequisicion;
import com.techsupply.erp.compras.dominio.Requisicion;
import com.techsupply.erp.compras.api.DetalleOCInputDto;
import com.techsupply.erp.compras.api.OrdenCompraInputDto;
import com.techsupply.erp.compras.api.OrdenCompraRespuesta;
import com.techsupply.erp.compras.api.RecepcionDetalleInputDto;
import com.techsupply.erp.compras.api.RecepcionInputDto;
import com.techsupply.erp.compras.api.RecepcionRespuesta;
import com.techsupply.erp.compras.datos.CuentaPorPagarRepository;
import com.techsupply.erp.compras.datos.RecepcionRepository;
import com.techsupply.erp.compras.dominio.CuentaPorPagar;
import com.techsupply.erp.compras.dominio.DetalleRecepcion;
import com.techsupply.erp.compras.dominio.EstadoCalidad;
import com.techsupply.erp.compras.dominio.Recepcion;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.eventos.RecepcionConfirmada;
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

@Service
public class OrdenCompraService implements ComprasApi {

    private static final String DEPARTAMENTO_COMPRAS_DEFAULT = "DEP-LOG";

    private final OrdenCompraRepository ordenCompraRepository;
    private final RequisicionRepository requisicionRepository;
    private final ReglasOrdenCompra reglas;
    private final GestionMaestraApi gestionMaestra;
    private final InventarioApi inventario;
    private final GeneradorSecuenciasService generadorSecuencias;
    private final UsuarioActualService usuarioActual;
    private final PublicadorEventos publicadorEventos;
    private final OrdenCompraMapper mapper;
    private final RecepcionRepository recepcionRepository;
    private final CuentaPorPagarRepository cuentaPorPagarRepository;

    public OrdenCompraService(OrdenCompraRepository ordenCompraRepository,
            RequisicionRepository requisicionRepository, ReglasOrdenCompra reglas,
            GestionMaestraApi gestionMaestra, InventarioApi inventario,
            GeneradorSecuenciasService generadorSecuencias,
            UsuarioActualService usuarioActual,
            PublicadorEventos publicadorEventos,
            OrdenCompraMapper mapper, RecepcionRepository recepcionRepository,
            CuentaPorPagarRepository cuentaPorPagarRepository) {
        this.ordenCompraRepository = ordenCompraRepository;
        this.requisicionRepository = requisicionRepository;
        this.reglas = reglas;
        this.gestionMaestra = gestionMaestra;
        this.inventario = inventario;
        this.generadorSecuencias = generadorSecuencias;
        this.usuarioActual = usuarioActual;
        this.publicadorEventos = publicadorEventos;
        this.mapper = mapper;
        this.recepcionRepository = recepcionRepository;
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
        gestionMaestra.consultarProveedor(input.proveedorId());
        OrdenCompra orden = new OrdenCompra(
                generadorSecuencias.generarFolio("ORDEN_COMPRA", "OC"),
                input.proveedorId(), departamentoCompra());
        orden.asignarCreadaPorUsuario(usuarioActual.id());
        for (DetalleOCInputDto detalleInput : input.detalles()) {
            var producto = gestionMaestra.consultarProducto(detalleInput.productoId());
            orden.agregarDetalle(new DetalleOC(producto.id(), detalleInput.cantidad(),
                    detalleInput.precioUnitario(), producto.tasaIva()));
        }
        // La orden permanece en BORRADOR hasta que el gerente de compras la emita (RF-009).
        return mapper.aRespuesta(ordenCompraRepository.save(orden));
    }

    @Override
    @Transactional
    public OrdenCompra crearDesdeRequisicion(Long requisicionId) {
        if (requisicionId == null) {
            throw new IllegalArgumentException("El id de requisición es obligatorio");
        }
        Requisicion requisicion = requisicionRepository.findById(requisicionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe la requisición " + requisicionId));
        if (requisicion.getEstado() != EstadoRequisicion.APROBADA) {
            throw new IllegalStateException(
                    "Solo una requisición aprobada puede convertirse en orden de compra");
        }
        if (requisicion.getDetalles().isEmpty()) {
            throw new IllegalStateException("La requisición no tiene detalles");
        }
        Long proveedorId = null;
        for (DetalleRequisicion detalle : requisicion.getDetalles()) {
            var producto = gestionMaestra.consultarProducto(detalle.getProductoId());
            if (producto.proveedorPrincipalId() == null) {
                throw new IllegalStateException("El producto " + producto.id()
                        + " no tiene proveedor principal asignado");
            }
            if (proveedorId == null) {
                proveedorId = producto.proveedorPrincipalId();
            } else if (!proveedorId.equals(producto.proveedorPrincipalId())) {
                throw new IllegalStateException("Los productos de la requisición tienen"
                        + " proveedores principales distintos; separa la requisición por proveedor");
            }
        }
        OrdenCompra orden = new OrdenCompra(
                generadorSecuencias.generarFolio("ORDEN_COMPRA", "OC"),
                proveedorId, departamentoCompra());
        orden.asignarCreadaPorUsuario(usuarioActual.id());
        for (DetalleRequisicion detalle : requisicion.getDetalles()) {
            var producto = gestionMaestra.consultarProducto(detalle.getProductoId());
            orden.agregarDetalle(new DetalleOC(producto.id(), detalle.getCantidad(),
                    producto.precio(), producto.tasaIva()));
        }
        requisicion.marcarConvertida();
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
                recepcion.getAlmacenId(), recepcion.getFecha(), recepcion.getEstado(),
                montoTotal);
    }

    private Long departamentoCompra() {
        try {
            return gestionMaestra.consultarDepartamentoPorCodigo(DEPARTAMENTO_COMPRAS_DEFAULT);
        } catch (EntityNotFoundException excepcion) {
            return 1L;
        }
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
        var almacen = gestionMaestra.consultarAlmacen(input.almacenId());
        var proveedor = gestionMaestra.consultarProveedor(orden.getProveedorId());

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

        Recepcion recepcion = new Recepcion(
                generadorSecuencias.generarFolio("RECEPCION", "REC"),
                orden, almacen.id(), usuarioActual.id());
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
            inventario.registrarEntradaCompra(
                    detalleOC.getProductoId(), almacen.id(),
                    detalleInput.cantidadRecibida(), detalleOC.getPrecioUnitario(),
                    recepcion.getId(), usuarioActual.id());
        }

        cuentaPorPagarRepository.save(new CuentaPorPagar(montoTotal, LocalDate.now(),
                LocalDate.now().plusDays(proveedor.diasCredito()), recepcion));
        orden.actualizarEstadoRecepcion();
        ordenCompraRepository.save(orden);
        publicadorEventos.publicar(new RecepcionConfirmada(recepcion.getId()));
        return new RecepcionRespuesta(recepcion.getId(), orden.getId(), almacen.id(),
                Instant.now(), recepcion.getEstado(), montoTotal);
    }
}
