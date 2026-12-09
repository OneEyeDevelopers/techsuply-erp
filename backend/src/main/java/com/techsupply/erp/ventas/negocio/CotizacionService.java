package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.busqueda.FiltroBusqueda;
import com.techsupply.erp.componentes.busqueda.ResultadoPaginado;
import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.maestra.api.ProductoDto;
import com.techsupply.erp.ventas.api.CotizacionDto;
import com.techsupply.erp.ventas.api.CotizacionInputDto;
import com.techsupply.erp.ventas.api.DetalleCotizacionDto;
import com.techsupply.erp.ventas.api.DetalleCotizacionInputDto;
import com.techsupply.erp.ventas.datos.CotizacionRepository;
import com.techsupply.erp.ventas.datos.ReferenciasVentas;
import com.techsupply.erp.ventas.dominio.Cotizacion;
import com.techsupply.erp.ventas.dominio.DetalleCotizacion;
import com.techsupply.erp.ventas.dominio.EstadoCotizacion;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CotizacionService {

    private final CotizacionRepository cotizacionRepository;
    private final ReferenciasVentas referencias;
    private final GestionMaestraApi gestionMaestraApi;
    private final GeneradorSecuenciasService generadorSecuencias;
    private final ValidadorNegocio validador;
    private final ServicioAuditoria auditoria;

    public CotizacionService(CotizacionRepository cotizacionRepository,
            ReferenciasVentas referencias,
            GestionMaestraApi gestionMaestraApi,
            GeneradorSecuenciasService generadorSecuencias,
            ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        this.cotizacionRepository = cotizacionRepository;
        this.referencias = referencias;
        this.gestionMaestraApi = gestionMaestraApi;
        this.generadorSecuencias = generadorSecuencias;
        this.validador = validador;
        this.auditoria = auditoria;
    }

    @Transactional
    public CotizacionDto crear(CotizacionInputDto dto) {
        validador.exigir(dto != null, "dto", "El cuerpo es obligatorio");
        validador.exigir(dto.clienteId() != null, "clienteId", "El cliente es obligatorio");
        validador.exigir(dto.vendedorId() != null, "vendedorId", "El vendedor es obligatorio");
        validador.exigir(dto.fechaVigencia() != null, "fechaVigencia", "La fecha de vigencia es obligatoria");
        validador.exigir(dto.detalles() != null && !dto.detalles().isEmpty(),
                "detalles", "Debe incluir al menos una partida");

        ClienteDto cliente = gestionMaestraApi.consultarCliente(dto.clienteId());
        if (!cliente.activo()) {
            throw new ExcepcionValidacion("clienteId",
                    "El cliente " + cliente.nombre() + " se encuentra inactivo");
        }

        List<Long> productoIds = dto.detalles().stream()
                .map(DetalleCotizacionInputDto::productoId)
                .distinct()
                .toList();
        Map<Long, ProductoDto> productosPorId = gestionMaestraApi.consultarProductos(productoIds)
                .stream()
                .collect(Collectors.toMap(ProductoDto::id, Function.identity()));

        String folio = generadorSecuencias.generarFolio("COTIZACION", "COT");
        Cotizacion cotizacion = new Cotizacion(
                folio,
                referencias.cliente(dto.clienteId()),
                referencias.empleado(dto.vendedorId()),
                LocalDate.now(),
                dto.fechaVigencia());

        for (DetalleCotizacionInputDto linea : dto.detalles()) {
            ProductoDto producto = productosPorId.get(linea.productoId());
            if (producto == null) {
                throw new EntityNotFoundException("No existe el producto " + linea.productoId());
            }
            if (!producto.activo()) {
                throw new ExcepcionValidacion("productoId",
                        "El producto " + producto.sku() + " está inactivo");
            }
            BigDecimal descuento = linea.descuentoPct() == null ? BigDecimal.ZERO : linea.descuentoPct();
            DetalleCotizacion detalle = new DetalleCotizacion(
                    referencias.producto(producto.id()),
                    linea.cantidad(),
                    producto.precio(),
                    descuento,
                    producto.tasaIva());
            cotizacion.agregarDetalle(detalle);
        }

        Cotizacion guardada = cotizacionRepository.save(cotizacion);
        CotizacionDto resultado = aDto(guardada);
        auditoria.registrar(guardada, null, resultado, AccionAuditoria.CREAR);
        return resultado;
    }

    @Transactional(readOnly = true)
    public CotizacionDto obtenerPorId(Long id) {
        return aDto(buscarEntidad(id));
    }

    @Transactional(readOnly = true)
    public ResultadoPaginado<CotizacionDto> listar(FiltroBusqueda filtro) {
        Sort orden = Sort.by(filtro.direccion(), filtro.orden());
        PageRequest pagina = PageRequest.of(filtro.pagina(), filtro.tamanio(), orden);
        Page<CotizacionDto> resultados = cotizacionRepository.findAll(pagina).map(this::aDto);
        return ResultadoPaginado.de(resultados);
    }

    @Transactional
    public CotizacionDto hacerVigente(Long id) {
        Cotizacion cotizacion = buscarEntidad(id);
        CotizacionDto anterior = aDto(cotizacion);
        cotizacion.hacerVigente();
        CotizacionDto actual = aDto(cotizacionRepository.save(cotizacion));
        auditoria.registrar(cotizacion, anterior, actual, AccionAuditoria.MODIFICAR);
        return actual;
    }

    @Transactional
    public CotizacionDto cancelar(Long id) {
        Cotizacion cotizacion = buscarEntidad(id);
        CotizacionDto anterior = aDto(cotizacion);
        cotizacion.cancelar();
        CotizacionDto actual = aDto(cotizacionRepository.save(cotizacion));
        auditoria.registrar(cotizacion, anterior, actual, AccionAuditoria.MODIFICAR);
        return actual;
    }

    @Transactional
    public CotizacionDto vencer(Long id) {
        Cotizacion cotizacion = buscarEntidad(id);
        CotizacionDto anterior = aDto(cotizacion);
        cotizacion.marcarVencida();
        CotizacionDto actual = aDto(cotizacionRepository.save(cotizacion));
        auditoria.registrar(cotizacion, anterior, actual, AccionAuditoria.MODIFICAR);
        return actual;
    }

    @Transactional
    public int vencerExpiradas() {
        List<Cotizacion> expiradas = cotizacionRepository
                .findAllByEstadoAndFechaVigenciaBefore(EstadoCotizacion.VIGENTE, LocalDate.now());
        for (Cotizacion cotizacion : expiradas) {
            CotizacionDto anterior = aDto(cotizacion);
            cotizacion.marcarVencida();
            CotizacionDto actual = aDto(cotizacionRepository.save(cotizacion));
            auditoria.registrar(cotizacion, anterior, actual, AccionAuditoria.MODIFICAR);
        }
        return expiradas.size();
    }

    private Cotizacion buscarEntidad(Long id) {
        return cotizacionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe la cotización " + id));
    }

    private CotizacionDto aDto(Cotizacion c) {
        List<DetalleCotizacionDto> lineas = c.getDetalles().stream()
                .map(d -> new DetalleCotizacionDto(
                        d.getId(),
                        d.getProducto().getId(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getDescuentoPct(),
                        d.getTasaIva(),
                        d.subtotal(),
                        d.importeIva()))
                .toList();
        return new CotizacionDto(
                c.getId(),
                c.getNumero(),
                c.getFecha(),
                c.getFechaVigencia(),
                c.getEstado(),
                c.getTotal(),
                c.getCliente().getId(),
                c.getVendedor().getId(),
                lineas);
    }
}
