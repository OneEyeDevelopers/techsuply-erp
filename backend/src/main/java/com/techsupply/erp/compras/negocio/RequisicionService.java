package com.techsupply.erp.compras.negocio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.ConstructorEspecificaciones;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.notificaciones.ServicioNotificaciones;
import com.techsupply.erp.compras.api.DetalleRequisicionDto;
import com.techsupply.erp.compras.api.RequisicionInputDto;
import com.techsupply.erp.compras.api.RequisicionRespuesta;
import com.techsupply.erp.compras.datos.RequisicionRepository;
import com.techsupply.erp.compras.dominio.DetalleRequisicion;
import com.techsupply.erp.compras.dominio.EstadoRequisicion;
import com.techsupply.erp.compras.dominio.Requisicion;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import jakarta.persistence.EntityNotFoundException;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RequisicionService {

    private final RequisicionRepository repositorio;
    private final GestionMaestraApi gestionMaestra;
    private final GeneradorSecuenciasService generadorSecuencias;
    private final UsuarioActualService usuarioActual;
    private final ServicioAuditoria auditoria;
    private final ServicioNotificaciones notificaciones;

    public RequisicionService(RequisicionRepository repositorio,
            GestionMaestraApi gestionMaestra,
            GeneradorSecuenciasService generadorSecuencias,
            UsuarioActualService usuarioActual,
            ServicioAuditoria auditoria,
            ServicioNotificaciones notificaciones) {
        this.repositorio = repositorio;
        this.gestionMaestra = gestionMaestra;
        this.generadorSecuencias = generadorSecuencias;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
        this.notificaciones = notificaciones;
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<RequisicionRespuesta> listar(FiltroBusqueda filtro, String estado) {
        Specification<Requisicion> especificacion =
                ConstructorEspecificaciones.construir(filtro, "numero");
        if (estado != null && !estado.isBlank()) {
            EstadoRequisicion valor =
                    EstadoRequisicion.valueOf(estado.toUpperCase(Locale.ROOT));
            especificacion = especificacion.and((root, query, builder) ->
                    builder.equal(root.get("estado"), valor));
        }
        Sort sort = Sort.by(filtro.direccion(), filtro.orden());
        Pageable pageable = PageRequest.of(filtro.pagina(), filtro.tamanio(), sort);
        Page<RequisicionRespuesta> pagina =
                repositorio.findAll(especificacion, pageable).map(this::aRespuesta);
        return ResultadoPaginado.de(pagina);
    }

    @Transactional(readOnly = true)
    public RequisicionRespuesta obtener(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id de requisición es obligatorio");
        }
        return aRespuesta(repositorio.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe la requisición " + id)));
    }

    @Transactional
    public RequisicionRespuesta crear(RequisicionInputDto input) {
        if (input == null || input.detalles() == null || input.detalles().isEmpty()) {
            throw new IllegalArgumentException("La requisición debe contener al menos un detalle");
        }
        Requisicion requisicion = new Requisicion(
                generadorSecuencias.generarFolio("REQUISICION", "REQ"), usuarioActual.id());
        for (var detalleInput : input.detalles()) {
            gestionMaestra.consultarProducto(detalleInput.productoId());
            requisicion.agregarDetalle(
                    new DetalleRequisicion(detalleInput.productoId(), detalleInput.cantidad()));
        }
        Requisicion guardada = repositorio.save(requisicion);
        auditoria.registrar(guardada, null, guardada, AccionAuditoria.CREAR);
        notificaciones.notificar("COMPRAS",
                "Nueva requisición " + guardada.getNumero() + " pendiente de revisión");
        return aRespuesta(guardada);
    }

    @Transactional
    public RequisicionRespuesta aprobar(Long id) {
        Requisicion requisicion = buscarRequisicion(id);
        requisicion.aprobar(usuarioActual.id());
        Requisicion guardada = repositorio.save(requisicion);
        auditoria.registrar(guardada, null, guardada, AccionAuditoria.AUTORIZAR);
        return aRespuesta(guardada);
    }

    @Transactional
    public RequisicionRespuesta rechazar(Long id, String motivo) {
        Requisicion requisicion = buscarRequisicion(id);
        requisicion.rechazar(usuarioActual.id(), motivo);
        Requisicion guardada = repositorio.save(requisicion);
        auditoria.registrar(guardada, null, guardada, AccionAuditoria.AUTORIZAR);
        return aRespuesta(guardada);
    }

    private Requisicion buscarRequisicion(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("El id de requisición es obligatorio");
        }
        return repositorio.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No existe la requisición " + id));
    }

    private RequisicionRespuesta aRespuesta(Requisicion requisicion) {
        var detalles = requisicion.getDetalles().stream()
                .map(this::aDetalleDto)
                .toList();
        return new RequisicionRespuesta(requisicion.getId(), requisicion.getNumero(),
                requisicion.getFecha(), requisicion.getEstado(), requisicion.getMotivoRechazo(),
                requisicion.getCreadaPorUsuarioId(), detalles);
    }

    private DetalleRequisicionDto aDetalleDto(DetalleRequisicion detalle) {
        var producto = gestionMaestra.consultarProducto(detalle.getProductoId());
        return new DetalleRequisicionDto(producto.id(), producto.sku(),
                producto.descripcion(), detalle.getCantidad());
    }
}
