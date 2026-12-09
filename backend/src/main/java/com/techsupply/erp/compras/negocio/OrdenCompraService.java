package com.techsupply.erp.compras.negocio;

import com.techsupply.erp.componentes.busqueda.ConstructorEspecificaciones;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.notificaciones.ServicioNotificaciones;
import com.techsupply.erp.componentes.reporteria.GeneradorPdf;
import com.techsupply.erp.compras.api.ComprasApi;
import com.techsupply.erp.compras.api.DetalleOCInputDto;
import com.techsupply.erp.compras.api.DevolucionContableDto;
import com.techsupply.erp.compras.api.DetalleRecepcionDto;
import com.techsupply.erp.compras.api.OrdenCompraInputDto;
import com.techsupply.erp.compras.api.OrdenCompraRespuesta;
import com.techsupply.erp.compras.api.OrdenContableDto;
import com.techsupply.erp.compras.api.RecepcionDetalleInputDto;
import com.techsupply.erp.compras.api.RecepcionInputDto;
import com.techsupply.erp.compras.api.RecepcionRespuesta;
import com.techsupply.erp.compras.api.RecepcionContableDto;
import com.techsupply.erp.compras.datos.CuentaPorPagarRepository;
import com.techsupply.erp.compras.datos.DevolucionProveedorRepository;
import com.techsupply.erp.compras.datos.OrdenCompraRepository;
import com.techsupply.erp.compras.datos.RecepcionRepository;
import com.techsupply.erp.compras.datos.RequisicionRepository;
import com.techsupply.erp.compras.dominio.CuentaPorPagar;
import com.techsupply.erp.compras.dominio.DetalleOC;
import com.techsupply.erp.compras.dominio.DevolucionProveedor;
import com.techsupply.erp.compras.dominio.DetalleRecepcion;
import com.techsupply.erp.compras.dominio.DetalleRequisicion;
import com.techsupply.erp.compras.dominio.EstadoCalidad;
import com.techsupply.erp.compras.dominio.EstadoOrdenCompra;
import com.techsupply.erp.compras.dominio.EstadoRequisicion;
import com.techsupply.erp.compras.dominio.OrdenCompra;
import com.techsupply.erp.compras.dominio.Recepcion;
import com.techsupply.erp.compras.dominio.Requisicion;
import com.techsupply.erp.comun.eventos.OrdenCompraEmitida;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.eventos.RecepcionConfirmada;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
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
    private final ServicioNotificaciones notificaciones;
    private final GeneradorPdf generadorPdf;
    private final OrdenCompraMapper mapper;
    private final RecepcionRepository recepcionRepository;
    private final CuentaPorPagarRepository cuentaPorPagarRepository;
    private final DevolucionProveedorRepository devolucionRepository;

    public OrdenCompraService(OrdenCompraRepository ordenCompraRepository,
            RequisicionRepository requisicionRepository, ReglasOrdenCompra reglas,
            GestionMaestraApi gestionMaestra, InventarioApi inventario,
            GeneradorSecuenciasService generadorSecuencias,
            UsuarioActualService usuarioActual,
            PublicadorEventos publicadorEventos,
            ServicioNotificaciones notificaciones,
            GeneradorPdf generadorPdf,
            OrdenCompraMapper mapper, RecepcionRepository recepcionRepository,
            CuentaPorPagarRepository cuentaPorPagarRepository,
            DevolucionProveedorRepository devolucionRepository) {
        this.ordenCompraRepository = ordenCompraRepository;
        this.requisicionRepository = requisicionRepository;
        this.reglas = reglas;
        this.gestionMaestra = gestionMaestra;
        this.inventario = inventario;
        this.generadorSecuencias = generadorSecuencias;
        this.usuarioActual = usuarioActual;
        this.publicadorEventos = publicadorEventos;
        this.notificaciones = notificaciones;
        this.generadorPdf = generadorPdf;
        this.mapper = mapper;
        this.recepcionRepository = recepcionRepository;
        this.cuentaPorPagarRepository = cuentaPorPagarRepository;
        this.devolucionRepository = devolucionRepository;
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<OrdenCompraRespuesta> listar(FiltroBusqueda filtro,
            String estado, Long proveedorId) {
        Specification<OrdenCompra> especificacion =
                ConstructorEspecificaciones.construir(filtro, "numero");
        if (estado != null && !estado.isBlank()) {
            EstadoOrdenCompra valor = EstadoOrdenCompra.valueOf(estado.toUpperCase(Locale.ROOT));
            especificacion = especificacion.and((root, query, builder) ->
                    builder.equal(root.get("estado"), valor));
        }
        if (proveedorId != null) {
            especificacion = especificacion.and((root, query, builder) ->
                    builder.equal(root.get("proveedorId"), proveedorId));
        }
        Sort sort = Sort.by(filtro.direccion(), filtro.orden());
        Pageable pageable = PageRequest.of(filtro.pagina(), filtro.tamanio(), sort);
        Page<OrdenCompraRespuesta> pagina = ordenCompraRepository
                .findAll(especificacion, pageable).map(mapper::aResumen);
        return ResultadoPaginado.de(pagina);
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

    @Transactional
    public OrdenCompraRespuesta actualizarBorrador(Long id, OrdenCompraInputDto input) {
        if (id == null) {
            throw new IllegalArgumentException("El id de orden de compra es obligatorio");
        }
        if (input == null || input.detalles() == null || input.detalles().isEmpty()) {
            throw new IllegalArgumentException("La orden debe contener al menos un detalle");
        }
        OrdenCompra orden = ordenCompraRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe la orden de compra " + id));
        if (orden.getEstado() != EstadoOrdenCompra.BORRADOR) {
            throw new IllegalStateException(
                    "Solo se puede modificar una orden en borrador (RN-C05)");
        }
        gestionMaestra.consultarProveedor(input.proveedorId());
        orden.cambiarProveedor(input.proveedorId());
        orden.limpiarDetalles();
        for (DetalleOCInputDto detalleInput : input.detalles()) {
            var producto = gestionMaestra.consultarProducto(detalleInput.productoId());
            orden.agregarDetalle(new DetalleOC(producto.id(), detalleInput.cantidad(),
                    detalleInput.precioUnitario(), producto.tasaIva()));
        }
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
        ordenCompraRepository.save(orden);
        publicadorEventos.publicar(new OrdenCompraEmitida(orden.getId()));
        for (DetalleOC detalle : orden.getDetalles()) {
            gestionMaestra.registrarPrecio(orden.getProveedorId(), detalle.getProductoId(),
                    detalle.getPrecioUnitario(), orden.getId());
        }
        var proveedor = gestionMaestra.consultarProveedor(orden.getProveedorId());
        if (proveedor.correo() != null && !proveedor.correo().isBlank()) {
            notificaciones.enviarEmail(proveedor.correo(),
                    "Orden de compra " + orden.getNumero(),
                    "TechSupply Solutions le envía la orden de compra " + orden.getNumero()
                            + " por " + orden.getTotal() + " MXN.");
        }
        return orden;
    }

    @Transactional
    public OrdenCompraRespuesta emitirComoRespuesta(Long id) {
        return mapper.aRespuesta(emitir(id));
    }

    @Transactional
    public OrdenCompraRespuesta cancelar(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id de orden de compra es obligatorio");
        }
        OrdenCompra orden = ordenCompraRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe la orden de compra " + id));
        orden.cancelar();
        return mapper.aRespuesta(ordenCompraRepository.save(orden));
    }

    @Transactional(readOnly = true)
    public byte[] generarPdf(Long id) {
        OrdenCompra orden = ordenCompraRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe la orden de compra " + id));
        var proveedor = gestionMaestra.consultarProveedor(orden.getProveedorId());
        List<Map<String, Object>> filas = orden.getDetalles().stream().map(detalle -> {
            var producto = gestionMaestra.consultarProducto(detalle.getProductoId());
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("sku", producto.sku());
            fila.put("descripcion", producto.descripcion());
            fila.put("cantidad", detalle.getCantidad());
            fila.put("precio", detalle.getPrecioUnitario());
            fila.put("subtotal", detalle.subtotal());
            fila.put("iva", detalle.importeIva());
            return fila;
        }).toList();
        BigDecimal subtotal = orden.getDetalles().stream()
                .map(DetalleOC::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal iva = orden.getDetalles().stream()
                .map(DetalleOC::importeIva).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("numero", orden.getNumero());
        datos.put("fecha", orden.getFecha());
        datos.put("proveedor", proveedor.nombre());
        datos.put("detalles", filas);
        datos.put("subtotal", subtotal);
        datos.put("iva", iva);
        datos.put("total", orden.getTotal());
        return generadorPdf.generar("orden-compra", datos);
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

    @Transactional(readOnly = true)
    public ResultadoPaginado<RecepcionRespuesta> listarRecepciones(FiltroBusqueda filtro) {
        Specification<Recepcion> especificacion =
                ConstructorEspecificaciones.construir(filtro, "numero");
        Sort sort = Sort.by(filtro.direccion(), filtro.orden());
        Pageable pageable = PageRequest.of(filtro.pagina(), filtro.tamanio(), sort);
        Page<RecepcionRespuesta> pagina = recepcionRepository
                .findAll(especificacion, pageable).map(this::aRecepcionRespuesta);
        return ResultadoPaginado.de(pagina);
    }

    @Transactional(readOnly = true)
    public RecepcionRespuesta obtenerRecepcion(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id de recepción es obligatorio");
        }
        return aRecepcionRespuesta(recepcionRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe la recepción " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public RecepcionContableDto consultarRecepcion(Long recepcionId) {
        Recepcion recepcion = recepcionRepository.findById(recepcionId).orElseThrow(() ->
                new EntityNotFoundException("No existe la recepción " + recepcionId));
        BigDecimal[] baseIva = baseIvaRecepcion(recepcion);
        return new RecepcionContableDto(recepcion.getId(), recepcion.getNumero(),
                recepcion.getFecha(), recepcion.getOrdenCompra().getProveedorId(),
                recepcion.getAlmacenId(), baseIva[0], baseIva[1],
                baseIva[0].add(baseIva[1]));
    }

    @Override
    @Transactional(readOnly = true)
    public DevolucionContableDto consultarDevolucion(Long devolucionId) {
        DevolucionProveedor devolucion = devolucionRepository.findById(devolucionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe la devolución " + devolucionId));
        DetalleRecepcion detalle = devolucion.getDetalleRecepcion();
        BigDecimal base = detalle.getPrecioUnitarioRecibido()
                .multiply(BigDecimal.valueOf(devolucion.getCantidad()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal iva = base.multiply(detalle.getDetalleOC().getTasaIva())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        Recepcion recepcion = detalle.getRecepcion();
        return new DevolucionContableDto(devolucion.getId(), devolucion.getNumero(),
                recepcion.getId(), recepcion.getOrdenCompra().getProveedorId(),
                base, iva, base.add(iva));
    }

    @Override
    @Transactional(readOnly = true)
    public OrdenContableDto consultarOrden(Long ordenId) {
        OrdenCompra orden = ordenCompraRepository.findById(ordenId).orElseThrow(() ->
                new EntityNotFoundException("No existe la orden " + ordenId));
        BigDecimal base = BigDecimal.ZERO;
        BigDecimal iva = BigDecimal.ZERO;
        for (DetalleOC detalle : orden.getDetalles()) {
            BigDecimal subtotal = detalle.getPrecioUnitario()
                    .multiply(BigDecimal.valueOf(detalle.getCantidad()))
                    .setScale(2, RoundingMode.HALF_UP);
            base = base.add(subtotal);
            iva = iva.add(subtotal.multiply(detalle.getTasaIva())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        }
        return new OrdenContableDto(orden.getId(), orden.getNumero(),
                orden.getProveedorId(), base, iva, base.add(iva));
    }

    private BigDecimal[] baseIvaRecepcion(Recepcion recepcion) {
        BigDecimal base = BigDecimal.ZERO;
        BigDecimal iva = BigDecimal.ZERO;
        for (DetalleRecepcion detalle : recepcion.getDetalles()) {
            if (detalle.getEstadoCalidad() != EstadoCalidad.ACEPTADA) {
                continue;
            }
            BigDecimal subtotal = detalle.getPrecioUnitarioRecibido()
                    .multiply(BigDecimal.valueOf(detalle.getCantidad()))
                    .setScale(2, RoundingMode.HALF_UP);
            base = base.add(subtotal);
            iva = iva.add(subtotal.multiply(detalle.getDetalleOC().getTasaIva())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
        }
        return new BigDecimal[] {base, iva};
    }

    @Transactional
    public RecepcionRespuesta autorizarRecepcion(Long id) {
        Recepcion recepcion = recepcionRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe la recepción " + id));
        if (!recepcion.requiereAutorizacion()) {
            throw new IllegalStateException("La recepción no requiere autorización");
        }
        if (recepcion.getRegistradaPorUsuarioId().equals(usuarioActual.id())) {
            throw new IllegalStateException(
                    "Segregación de funciones: no puedes autorizar tu propia recepción (RN-S11)");
        }
        recepcion.confirmar();
        recepcionRepository.save(recepcion);
        aplicarRecepcion(recepcion);
        return aRecepcionRespuesta(recepcion);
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
        if (orden.getEstado() == EstadoOrdenCompra.CANCELADA
                || orden.getEstado() == EstadoOrdenCompra.RECIBIDA) {
            throw new IllegalStateException("La orden de compra no admite nuevas recepciones");
        }
        gestionMaestra.consultarAlmacen(input.almacenId());

        Map<Long, DetalleOC> detallesPorId = new HashMap<>();
        orden.getDetalles().forEach(detalle -> detallesPorId.put(detalle.getId(), detalle));
        Map<Long, Integer> cantidades = new HashMap<>();
        boolean diferenciaPrecio = false;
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
            BigDecimal precioRecibido = detalleInput.precioUnitarioRecibido() == null
                    ? detalle.getPrecioUnitario()
                    : detalleInput.precioUnitarioRecibido();
            if (precioRecibido.compareTo(detalle.getPrecioUnitario()) != 0) {
                diferenciaPrecio = true;
            }
            if (detalleInput.estadoCalidad() == EstadoCalidad.RECHAZADA
                    && (detalleInput.motivoRechazo() == null
                            || detalleInput.motivoRechazo().isBlank())) {
                throw new IllegalArgumentException(
                        "Las líneas rechazadas requieren un motivo (RN-C07)");
            }
        }

        Recepcion recepcion = new Recepcion(
                generadorSecuencias.generarFolio("RECEPCION", "REC"),
                orden, input.almacenId(), usuarioActual.id());
        for (RecepcionDetalleInputDto detalleInput : input.detalles()) {
            DetalleOC detalleOC = detallesPorId.get(detalleInput.detalleOcId());
            BigDecimal precioRecibido = detalleInput.precioUnitarioRecibido() == null
                    ? detalleOC.getPrecioUnitario()
                    : detalleInput.precioUnitarioRecibido();
            EstadoCalidad calidad = detalleInput.estadoCalidad() == null
                    ? EstadoCalidad.ACEPTADA
                    : detalleInput.estadoCalidad();
            recepcion.agregarDetalle(new DetalleRecepcion(detalleOC,
                    detalleInput.cantidadRecibida(), precioRecibido, calidad,
                    detalleInput.motivoRechazo()));
        }
        orden.agregarRecepcion(recepcion);
        recepcionRepository.saveAndFlush(recepcion);

        if (diferenciaPrecio) {
            // RN-C07: la diferencia de precio exige autorización del gerente de compras.
            return aRecepcionRespuesta(recepcion);
        }
        recepcion.confirmar();
        recepcionRepository.save(recepcion);
        aplicarRecepcion(recepcion);
        return aRecepcionRespuesta(recepcion);
    }

    /** Aplica la recepción confirmada: entradas de inventario, cuenta por pagar y evento. */
    private void aplicarRecepcion(Recepcion recepcion) {
        OrdenCompra orden = recepcion.getOrdenCompra();
        var proveedor = gestionMaestra.consultarProveedor(orden.getProveedorId());
        BigDecimal monto = BigDecimal.ZERO;
        for (DetalleRecepcion detalle : recepcion.getDetalles()) {
            if (detalle.getEstadoCalidad() != EstadoCalidad.ACEPTADA) {
                continue;
            }
            DetalleOC detalleOC = detalle.getDetalleOC();
            inventario.registrarEntradaCompra(detalleOC.getProductoId(),
                    recepcion.getAlmacenId(), detalle.getCantidad(),
                    detalle.getPrecioUnitarioRecibido(), recepcion.getId(), usuarioActual.id());
            BigDecimal subtotal = detalle.getPrecioUnitarioRecibido()
                    .multiply(BigDecimal.valueOf(detalle.getCantidad()))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal iva = subtotal.multiply(detalleOC.getTasaIva())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            monto = monto.add(subtotal).add(iva);
        }
        if (monto.signum() > 0) {
            cuentaPorPagarRepository.save(new CuentaPorPagar(monto, LocalDate.now(),
                    LocalDate.now().plusDays(proveedor.diasCredito()), recepcion));
        }
        orden.actualizarEstadoRecepcion();
        ordenCompraRepository.save(orden);
        publicadorEventos.publicar(new RecepcionConfirmada(recepcion.getId()));
    }

    private RecepcionRespuesta aRecepcionRespuesta(Recepcion recepcion) {
        BigDecimal montoTotal = recepcion.getDetalles().stream()
                .filter(detalle -> detalle.getEstadoCalidad() == EstadoCalidad.ACEPTADA)
                .map(this::montoLinea)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        var detalles = recepcion.getDetalles().stream()
                .map(detalle -> {
                    var producto = gestionMaestra.consultarProducto(
                            detalle.getDetalleOC().getProductoId());
                    return new DetalleRecepcionDto(producto.id(), producto.sku(),
                            producto.descripcion(), detalle.getCantidad(),
                            detalle.getPrecioUnitarioRecibido(), detalle.getEstadoCalidad(),
                            detalle.getMotivoRechazo(), detalle.getId());
                })
                .toList();
        return new RecepcionRespuesta(recepcion.getId(), recepcion.getNumero(),
                recepcion.getOrdenCompra().getId(),
                recepcion.getAlmacenId(), recepcion.getFecha(), recepcion.getEstado(),
                montoTotal, detalles);
    }

    private BigDecimal montoLinea(DetalleRecepcion detalle) {
        BigDecimal subtotal = detalle.getPrecioUnitarioRecibido()
                .multiply(BigDecimal.valueOf(detalle.getCantidad()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal iva = subtotal.multiply(detalle.getDetalleOC().getTasaIva())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return subtotal.add(iva);
    }

    private Long departamentoCompra() {
        try {
            return gestionMaestra.consultarDepartamentoPorCodigo(DEPARTAMENTO_COMPRAS_DEFAULT);
        } catch (EntityNotFoundException excepcion) {
            return 1L;
        }
    }
}
