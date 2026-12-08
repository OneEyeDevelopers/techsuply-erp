package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.eventos.OrdenConfirmada;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.inventario.api.InventarioApi;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.ventas.api.ConvertirCotizacionDto;
import com.techsupply.erp.ventas.api.DetalleOVDto;
import com.techsupply.erp.ventas.api.OrdenVentaDto;
import com.techsupply.erp.ventas.datos.CotizacionRepository;
import com.techsupply.erp.ventas.datos.OrdenVentaRepository;
import com.techsupply.erp.ventas.datos.ReferenciasVentas;
import com.techsupply.erp.ventas.dominio.Cotizacion;
import com.techsupply.erp.ventas.dominio.DetalleOV;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrdenVentaService {

    private final OrdenVentaRepository ordenVentaRepository;
    private final CotizacionRepository cotizacionRepository;
    private final ReferenciasVentas referencias;
    private final GestionMaestraApi gestionMaestraApi;
    private final InventarioApi inventarioApi;
    private final CreditoClienteService creditoClienteService;
    private final GeneradorSecuenciasService generadorSecuencias;
    private final UsuarioActualService usuarioActual;
    private final PublicadorEventos publicadorEventos;
    private final ValidadorNegocio validador;
    private final ServicioAuditoria auditoria;

    public OrdenVentaService(OrdenVentaRepository ordenVentaRepository,
            CotizacionRepository cotizacionRepository,
            ReferenciasVentas referencias,
            GestionMaestraApi gestionMaestraApi,
            InventarioApi inventarioApi,
            CreditoClienteService creditoClienteService,
            GeneradorSecuenciasService generadorSecuencias,
            UsuarioActualService usuarioActual,
            PublicadorEventos publicadorEventos,
            ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        this.ordenVentaRepository = ordenVentaRepository;
        this.cotizacionRepository = cotizacionRepository;
        this.referencias = referencias;
        this.gestionMaestraApi = gestionMaestraApi;
        this.inventarioApi = inventarioApi;
        this.creditoClienteService = creditoClienteService;
        this.generadorSecuencias = generadorSecuencias;
        this.usuarioActual = usuarioActual;
        this.publicadorEventos = publicadorEventos;
        this.validador = validador;
        this.auditoria = auditoria;
    }

    @Transactional
    public OrdenVentaDto convertirDesdeCotizacion(Long cotizacionId, ConvertirCotizacionDto dto) {
        validador.exigir(dto != null, "dto", "El cuerpo es obligatorio");
        validador.exigir(dto.almacenId() != null, "almacenId", "El almacén es obligatorio");

        Cotizacion cotizacion = cotizacionRepository.findById(cotizacionId)
                .orElseThrow(() -> new EntityNotFoundException("No existe la cotización " + cotizacionId));
        gestionMaestraApi.consultarAlmacen(dto.almacenId());

        Long usuarioId = usuarioActual.id();
        String folioOrden = generadorSecuencias.generarFolio("ORDEN_VENTA", "OV");

        OrdenVenta orden = cotizacion.convertirEnOrden(
                folioOrden,
                referencias.almacen(dto.almacenId()),
                referencias.usuario(usuarioId),
                dto.canal());

        cotizacionRepository.save(cotizacion);
        OrdenVenta guardada = ordenVentaRepository.save(orden);
        OrdenVentaDto resultado = aDto(guardada);
        auditoria.registrar(guardada, null, resultado, AccionAuditoria.CREAR);
        return resultado;
    }

    @Transactional
    public OrdenVentaDto confirmar(Long ordenId) {
        OrdenVenta orden = buscarEntidad(ordenId);
        OrdenVentaDto anterior = aDto(orden);

        validador.exigir(orden.getAlmacen() != null, "almacenId",
                "La orden debe tener un almacén asignado antes de confirmarse");

        creditoClienteService.validarCreditoParaMonto(
                orden.getCliente().getId(), orden.getTotal());

        Long almacenId = orden.getAlmacen().getId();
        for (DetalleOV detalle : orden.getDetalles()) {
            inventarioApi.reservar(detalle.getProducto().getId(), almacenId, detalle.getCantidad());
        }

        orden.confirmar();
        OrdenVenta guardada = ordenVentaRepository.save(orden);
        OrdenVentaDto actual = aDto(guardada);
        auditoria.registrar(guardada, anterior, actual, AccionAuditoria.MODIFICAR);

        publicadorEventos.publicar(new OrdenConfirmada(guardada.getId()));
        return actual;
    }

    @Transactional(readOnly = true)
    public OrdenVentaDto obtenerPorId(Long id) {
        return aDto(buscarEntidad(id));
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<OrdenVentaDto> listar(FiltroBusqueda filtro) {
        Sort orden = Sort.by(filtro.direccion(), filtro.orden());
        PageRequest pagina = PageRequest.of(filtro.pagina(), filtro.tamanio(), orden);
        Page<OrdenVentaDto> resultados = ordenVentaRepository.findAll(pagina).map(this::aDto);
        return ResultadoPaginado.de(resultados);
    }

    private OrdenVenta buscarEntidad(Long id) {
        return ordenVentaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe la orden de venta " + id));
    }

    public OrdenVentaDto aDto(OrdenVenta o) {
        List<DetalleOVDto> lineas = o.getDetalles().stream()
                .map(d -> new DetalleOVDto(
                        d.getId(),
                        d.getProducto().getId(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getDescuentoPct(),
                        d.getTasaIva(),
                        d.subtotal(),
                        d.importeIva()))
                .toList();
        return new OrdenVentaDto(
                o.getId(),
                o.getNumero(),
                o.getFecha(),
                o.getCanal(),
                o.getEstado(),
                o.getTotal(),
                o.getCliente().getId(),
                o.getAlmacen() == null ? null : o.getAlmacen().getId(),
                o.getVendedor() == null ? null : o.getVendedor().getId(),
                o.getCotizacion() == null ? null : o.getCotizacion().getId(),
                lineas);
    }
}
