package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.eventos.RemisionEmitida;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.ventas.api.DetalleRemisionDto;
import com.techsupply.erp.ventas.api.RemisionDto;
import com.techsupply.erp.ventas.datos.OrdenVentaRepository;
import com.techsupply.erp.ventas.datos.RemisionRepository;
import com.techsupply.erp.ventas.dominio.DetalleOV;
import com.techsupply.erp.ventas.dominio.DetalleRemision;
import com.techsupply.erp.ventas.dominio.EstadoOrdenVenta;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import com.techsupply.erp.ventas.dominio.Remision;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RemisionService {

    private final RemisionRepository remisionRepository;
    private final OrdenVentaRepository ordenVentaRepository;
    private final InventarioApi inventarioApi;
    private final GeneradorSecuenciasService generadorSecuencias;
    private final UsuarioActualService usuarioActual;
    private final PublicadorEventos publicadorEventos;
    private final ValidadorNegocio validador;
    private final ServicioAuditoria auditoria;

    public RemisionService(RemisionRepository remisionRepository,
            OrdenVentaRepository ordenVentaRepository,
            InventarioApi inventarioApi,
            GeneradorSecuenciasService generadorSecuencias,
            UsuarioActualService usuarioActual,
            PublicadorEventos publicadorEventos,
            ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        this.remisionRepository = remisionRepository;
        this.ordenVentaRepository = ordenVentaRepository;
        this.inventarioApi = inventarioApi;
        this.generadorSecuencias = generadorSecuencias;
        this.usuarioActual = usuarioActual;
        this.publicadorEventos = publicadorEventos;
        this.validador = validador;
        this.auditoria = auditoria;
    }

    @Transactional
    public RemisionDto emitirDesdeOrden(Long ordenId) {
        OrdenVenta orden = ordenVentaRepository.findById(ordenId)
                .orElseThrow(() -> new EntityNotFoundException("No existe la orden de venta " + ordenId));

        validador.exigir(orden.getEstado() == EstadoOrdenVenta.CONFIRMADA, "estado",
                "Solo se pueden remitir órdenes en estado CONFIRMADA");
        validador.exigir(orden.getAlmacen() != null, "almacenId",
                "La orden debe tener un almacén asignado");
        validador.exigir(!orden.getDetalles().isEmpty(), "detalles",
                "La orden no tiene partidas para remitir");

        Long usuarioId = usuarioActual.id();
        Long almacenId = orden.getAlmacen().getId();
        String folio = generadorSecuencias.generarFolio("REMISION", "REM");
        Remision remision = new Remision(folio, orden, orden.getAlmacen(), usuarioId);

        for (DetalleOV detalleOv : orden.getDetalles()) {
            BigDecimal costoConsultado = inventarioApi.consultarCostoPromedio(
                    detalleOv.getProducto().getId(), almacenId);
            BigDecimal costoPromedio = costoConsultado != null ? costoConsultado : BigDecimal.ZERO;
            remision.agregarDetalle(new DetalleRemision(
                    detalleOv, detalleOv.getCantidad(), costoPromedio));
        }

        Remision guardada = remisionRepository.save(remision);

        for (DetalleRemision detalle : guardada.getDetalles()) {
            inventarioApi.registrarSalidaVenta(
                    detalle.getDetalleOV().getProducto().getId(),
                    almacenId,
                    detalle.getCantidad(),
                    guardada.getId(),
                    usuarioId);
        }

        orden.marcarRemitida();
        ordenVentaRepository.save(orden);

        RemisionDto resultado = aDto(guardada);
        auditoria.registrar(guardada, null, resultado, AccionAuditoria.CREAR);
        publicadorEventos.publicar(new RemisionEmitida(guardada.getId(), orden.getId()));
        return resultado;
    }

    @Transactional(readOnly = true)
    public RemisionDto obtenerPorId(Long id) {
        Remision remision = remisionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe la remisión " + id));
        return aDto(remision);
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<RemisionDto> listar(FiltroBusqueda filtro) {
        Sort orden = Sort.by(filtro.direccion(), filtro.orden());
        PageRequest pagina = PageRequest.of(filtro.pagina(), filtro.tamanio(), orden);
        Page<RemisionDto> resultados = remisionRepository.findAll(pagina).map(this::aDto);
        return ResultadoPaginado.de(resultados);
    }

    public RemisionDto aDto(Remision r) {
        List<DetalleRemisionDto> lineas = r.getDetalles().stream()
                .map(d -> new DetalleRemisionDto(
                        d.getId(),
                        d.getDetalleOV().getId(),
                        d.getDetalleOV().getProducto().getId(),
                        d.getCantidad(),
                        d.getCostoUnitario()))
                .toList();
        return new RemisionDto(
                r.getId(),
                r.getNumero(),
                r.getFecha(),
                r.getOrdenVenta().getId(),
                r.getAlmacen().getId(),
                lineas);
    }
}
