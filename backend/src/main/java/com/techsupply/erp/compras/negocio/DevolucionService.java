package com.techsupply.erp.compras.negocio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.notificaciones.ServicioNotificaciones;
import com.techsupply.erp.compras.api.DevolucionInputDto;
import com.techsupply.erp.compras.api.DevolucionRespuesta;
import com.techsupply.erp.compras.datos.DevolucionProveedorRepository;
import com.techsupply.erp.compras.datos.RecepcionRepository;
import com.techsupply.erp.compras.dominio.DevolucionProveedor;
import com.techsupply.erp.compras.dominio.DetalleRecepcion;
import com.techsupply.erp.compras.dominio.EstadoCalidad;
import com.techsupply.erp.compras.dominio.EstadoRecepcion;
import com.techsupply.erp.compras.dominio.Recepcion;
import com.techsupply.erp.comun.eventos.DevolucionRegistrada;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProductoDto;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * RN-C08: devoluciones a proveedor contra una recepción confirmada. La salida
 * de inventario se aplica en la misma transacción (movimiento
 * {@code DEVOLUCION_COMPRA}) y se publica {@link DevolucionRegistrada} para
 * que Contabilidad cancele la parte proporcional de la cuenta por pagar.
 */
@Service
public class DevolucionService {

    private final DevolucionProveedorRepository devoluciones;
    private final RecepcionRepository recepciones;
    private final GestionMaestraApi gestionMaestra;
    private final InventarioApi inventario;
    private final GeneradorSecuenciasService secuencias;
    private final UsuarioActualService usuarioActual;
    private final ServicioAuditoria auditoria;
    private final ServicioNotificaciones notificaciones;
    private final PublicadorEventos publicadorEventos;

    public DevolucionService(DevolucionProveedorRepository devoluciones,
            RecepcionRepository recepciones,
            GestionMaestraApi gestionMaestra,
            InventarioApi inventario,
            GeneradorSecuenciasService secuencias,
            UsuarioActualService usuarioActual,
            ServicioAuditoria auditoria,
            ServicioNotificaciones notificaciones,
            PublicadorEventos publicadorEventos) {
        this.devoluciones = devoluciones;
        this.recepciones = recepciones;
        this.gestionMaestra = gestionMaestra;
        this.inventario = inventario;
        this.secuencias = secuencias;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
        this.notificaciones = notificaciones;
        this.publicadorEventos = publicadorEventos;
    }

    @Transactional
    public DevolucionRespuesta crear(DevolucionInputDto input) {
        if (input == null || input.motivo() == null || input.motivo().isBlank()) {
            throw new IllegalArgumentException("La devolución requiere un motivo");
        }
        Recepcion recepcion = recepciones.findById(input.recepcionId()).orElseThrow(() ->
                new EntityNotFoundException("No existe la recepción " + input.recepcionId()));
        if (recepcion.getEstado() != EstadoRecepcion.CONFIRMADA
                && recepcion.getEstado() != EstadoRecepcion.RECIBIDA) {
            throw new IllegalStateException(
                    "Solo se puede devolver sobre una recepción confirmada");
        }
        DetalleRecepcion detalle = recepcion.getDetalles().stream()
                .filter(linea -> linea.getId().equals(input.detalleRecepcionId()))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "La recepción no incluye la línea " + input.detalleRecepcionId()));
        if (detalle.getEstadoCalidad() != EstadoCalidad.ACEPTADA) {
            throw new IllegalStateException(
                    "No se puede devolver una línea con calidad no aceptada");
        }
        int yaDevuelto = devoluciones.sumarDevuelto(detalle.getId());
        if (input.cantidad() <= 0 || input.cantidad() > detalle.getCantidad() - yaDevuelto) {
            throw new IllegalStateException(
                    "La cantidad excede lo recibido pendiente de devolver");
        }
        DevolucionProveedor devolucion = new DevolucionProveedor(
                secuencias.generarFolio("DEVOLUCION_PROVEEDOR", "DEV"),
                detalle, input.cantidad(), input.motivo().trim(), usuarioActual.id());
        devoluciones.save(devolucion);
        inventario.registrarDevolucionProveedor(detalle.getDetalleOC().getProductoId(),
                recepcion.getAlmacenId(), input.cantidad(),
                detalle.getPrecioUnitarioRecibido(), devolucion.getId(), usuarioActual.id());
        publicadorEventos.publicar(new DevolucionRegistrada(devolucion.getId()));
        notificaciones.notificar("COMPRAS",
                "Devolución " + devolucion.getNumero() + " registrada contra "
                        + recepcion.getNumero());
        var respuesta = aRespuesta(devolucion, recepcion);
        // Se audita el DTO plano y no la entidad: serializar el grafo JPA
        // completo (devolución → detalle → recepción → orden) rompe el JSON.
        auditoria.registrar("devoluciones_proveedor", devolucion.getId(), null,
                respuesta, AccionAuditoria.CREAR);
        return respuesta;
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<DevolucionRespuesta> listar(FiltroBusqueda filtro) {
        var pagina = devoluciones.findAll(PageRequest.of(filtro.pagina(), filtro.tamanio(),
                Sort.by(filtro.direccion(), filtro.orden().equals("fecha")
                        ? "fecha" : "id")));
        Map<Long, Recepcion> recepcionesPorId = recepciones
                .findAllById(pagina.getContent().stream()
                        .map(d -> d.getDetalleRecepcion().getRecepcion().getId())
                        .distinct().toList())
                .stream().collect(Collectors.toMap(Recepcion::getId, Function.identity()));
        List<Long> productoIds = pagina.getContent().stream()
                .map(d -> d.getDetalleRecepcion().getDetalleOC().getProductoId())
                .distinct().toList();
        Map<Long, ProductoDto> productos = gestionMaestra.consultarProductos(productoIds)
                .stream().collect(Collectors.toMap(ProductoDto::id, Function.identity()));
        return ResultadoPaginado.de(pagina.map(d -> aRespuesta(d,
                recepcionesPorId.get(d.getDetalleRecepcion().getRecepcion().getId()),
                productos)));
    }

    @Transactional(readOnly = true)
    public List<DevolucionRespuesta> listarPorRecepcion(Long recepcionId) {
        Recepcion recepcion = recepciones.findById(recepcionId).orElseThrow(() ->
                new EntityNotFoundException("No existe la recepción " + recepcionId));
        return devoluciones.findAllByDetalleRecepcion_Recepcion_IdOrderByFechaDesc(recepcionId)
                .stream().map(d -> aRespuesta(d, recepcion)).toList();
    }

    private DevolucionRespuesta aRespuesta(DevolucionProveedor devolucion,
            Recepcion recepcion) {
        ProductoDto producto = gestionMaestra.consultarProducto(
                devolucion.getDetalleRecepcion().getDetalleOC().getProductoId());
        return aRespuesta(devolucion, recepcion, Map.of(producto.id(), producto));
    }

    private DevolucionRespuesta aRespuesta(DevolucionProveedor devolucion,
            Recepcion recepcion, Map<Long, ProductoDto> productos) {
        ProductoDto producto = productos.getOrDefault(
                devolucion.getDetalleRecepcion().getDetalleOC().getProductoId(),
                new ProductoDto(0L, "", "", "", java.math.BigDecimal.ZERO,
                        java.math.BigDecimal.ZERO, 0L, 0L, null, null, null, null, false));
        var almacen = gestionMaestra.consultarAlmacen(recepcion.getAlmacenId());
        return new DevolucionRespuesta(devolucion.getId(), devolucion.getNumero(),
                devolucion.getFecha(), recepcion.getId(), recepcion.getNumero(),
                producto.id(), producto.sku(), producto.descripcion(),
                recepcion.getAlmacenId(), almacen.nombre(), devolucion.getCantidad(),
                devolucion.getDetalleRecepcion().getPrecioUnitarioRecibido(),
                devolucion.getMotivo(), devolucion.getRegistradaPorUsuarioId());
    }
}
