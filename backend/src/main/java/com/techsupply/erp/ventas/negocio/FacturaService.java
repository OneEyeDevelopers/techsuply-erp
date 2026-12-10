package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.comun.eventos.FacturaEmitida;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.tipos.GeneradorSecuenciasService;
import com.techsupply.erp.ventas.api.FacturaDto;
import com.techsupply.erp.ventas.api.PagoDto;
import com.techsupply.erp.ventas.datos.FacturaRepository;
import com.techsupply.erp.ventas.datos.OrdenVentaRepository;
import com.techsupply.erp.ventas.datos.PagoRepository;
import com.techsupply.erp.ventas.datos.RemisionRepository;
import com.techsupply.erp.ventas.dominio.DetalleOV;
import com.techsupply.erp.ventas.dominio.Factura;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import com.techsupply.erp.ventas.dominio.Pago;
import com.techsupply.erp.ventas.dominio.Remision;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacturaService {

    private static final ZoneId ZONA_MEXICO = ZoneId.of("America/Mexico_City");

    private final FacturaRepository facturaRepository;
    private final RemisionRepository remisionRepository;
    private final OrdenVentaRepository ordenVentaRepository;
    private final PagoRepository pagoRepository;
    private final GeneradorSecuenciasService generadorSecuencias;
    private final PublicadorEventos publicadorEventos;
    private final ServicioAuditoria auditoria;

    public FacturaService(FacturaRepository facturaRepository,
            RemisionRepository remisionRepository,
            OrdenVentaRepository ordenVentaRepository,
            GeneradorSecuenciasService generadorSecuencias,
            PublicadorEventos publicadorEventos,
            ServicioAuditoria auditoria) {
        this(facturaRepository, remisionRepository, ordenVentaRepository, null,
                generadorSecuencias, publicadorEventos, auditoria);
    }

    @Autowired
    public FacturaService(FacturaRepository facturaRepository,
            RemisionRepository remisionRepository,
            OrdenVentaRepository ordenVentaRepository,
            PagoRepository pagoRepository,
            GeneradorSecuenciasService generadorSecuencias,
            PublicadorEventos publicadorEventos,
            ServicioAuditoria auditoria) {
        this.facturaRepository = facturaRepository;
        this.remisionRepository = remisionRepository;
        this.ordenVentaRepository = ordenVentaRepository;
        this.pagoRepository = pagoRepository;
        this.generadorSecuencias = generadorSecuencias;
        this.publicadorEventos = publicadorEventos;
        this.auditoria = auditoria;
    }

    @Transactional
    public FacturaDto emitirDesdeRemision(Long remisionId) {
        if (remisionId == null) {
            throw new IllegalArgumentException("El identificador de la remisión es obligatorio");
        }
        Optional<Factura> existente = facturaRepository.findByRemisionId(remisionId);
        if (existente.isPresent()) {
            return aDto(existente.get());
        }

        Remision remision = remisionRepository.findById(remisionId)
                .orElseThrow(() -> new EntityNotFoundException("No existe la remisión " + remisionId));

        OrdenVenta orden = remision.getOrdenVenta();
        BigDecimal montoBase = orden.getDetalles().stream()
                .map(DetalleOV::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal impuestos = orden.getDetalles().stream()
                .map(DetalleOV::importeIva)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        int plazoDias = orden.getCliente().getPlazoCreditoDias() != null
                ? orden.getCliente().getPlazoCreditoDias()
                : 0;
        LocalDate fechaEmision = LocalDate.now(ZONA_MEXICO);
        LocalDate fechaVencimiento = fechaEmision.plusDays(Math.max(plazoDias, 0));

        String folio = generadorSecuencias.generarFolio("FACTURA", "FAC");
        Factura factura = new Factura(folio, remision, fechaEmision, fechaVencimiento, montoBase, impuestos);
        Factura guardada = facturaRepository.save(factura);

        orden.marcarFacturada();
        ordenVentaRepository.save(orden);

        FacturaDto dto = aDto(guardada);
        auditoria.registrar(guardada, null, dto, AccionAuditoria.CREAR);
        publicadorEventos.publicar(new FacturaEmitida(guardada.getId()));
        return dto;
    }

    @Transactional(readOnly = true)
    public List<FacturaDto> listar() {
        return facturaRepository.findAllByOrderByFechaDescIdDesc().stream()
                .map(this::aDtoConPagosDesdeRepo)
                .toList();
    }

    @Transactional(readOnly = true)
    public FacturaDto obtenerPorId(Long id) {
        Factura factura = facturaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe la factura " + id));
        return aDtoConPagosDesdeRepo(factura);
    }

    private FacturaDto aDtoConPagosDesdeRepo(Factura f) {
        List<Pago> pagos = (pagoRepository != null && f.getId() != null)
                ? pagoRepository.findByFacturaIdOrderByFechaAscIdAsc(f.getId())
                : List.of();
        return aDtoConPagos(f, pagos);
    }

    public FacturaDto aDto(Factura f) {
        return aDtoConPagos(f, List.of());
    }

    public FacturaDto aDtoConPagos(Factura f, List<Pago> pagos) {
        Remision rem = f.getRemision();
        OrdenVenta ov = rem.getOrdenVenta();
        List<PagoDto> pagosDto = pagos.stream()
                .map(p -> new PagoDto(
                        p.getId(),
                        f.getId(),
                        p.getMonto(),
                        p.getFecha(),
                        p.getMedio(),
                        p.getReferencia(),
                        p.getRegistradoPorUsuarioId()))
                .toList();
        return new FacturaDto(
                f.getId(),
                f.getNumero(),
                rem.getId(),
                rem.getNumero(),
                ov.getId(),
                ov.getNumero(),
                ov.getCliente().getId(),
                ov.getCliente().getNombre(),
                f.getFecha(),
                f.getFechaVencimiento(),
                f.getMontoBase(),
                f.getImpuestos(),
                f.total(),
                f.saldo(),
                f.estado(),
                pagosDto);
    }
}
