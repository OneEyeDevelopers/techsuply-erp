package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.componentes.auditoria.AccionAuditoria;
import com.techsupply.erp.componentes.auditoria.ServicioAuditoria;
import com.techsupply.erp.componentes.validacion.ValidadorNegocio;
import com.techsupply.erp.comun.eventos.PagoRegistrado;
import com.techsupply.erp.comun.eventos.PublicadorEventos;
import com.techsupply.erp.comun.seguridad.UsuarioActualService;
import com.techsupply.erp.ventas.api.PagoDto;
import com.techsupply.erp.ventas.datos.FacturaRepository;
import com.techsupply.erp.ventas.datos.PagoRepository;
import com.techsupply.erp.ventas.dominio.Factura;
import com.techsupply.erp.ventas.dominio.MedioPago;
import com.techsupply.erp.ventas.dominio.Pago;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagoService {

    private static final ZoneId ZONA_MEXICO = ZoneId.of("America/Mexico_City");

    private final FacturaRepository facturaRepository;
    private final PagoRepository pagoRepository;
    private final UsuarioActualService usuarioActual;
    private final PublicadorEventos publicadorEventos;
    private final ValidadorNegocio validador;
    private final ServicioAuditoria auditoria;

    public PagoService(FacturaRepository facturaRepository,
            PagoRepository pagoRepository,
            UsuarioActualService usuarioActual,
            PublicadorEventos publicadorEventos,
            ValidadorNegocio validador,
            ServicioAuditoria auditoria) {
        this.facturaRepository = facturaRepository;
        this.pagoRepository = pagoRepository;
        this.usuarioActual = usuarioActual;
        this.publicadorEventos = publicadorEventos;
        this.validador = validador;
        this.auditoria = auditoria;
    }

    @Transactional
    public PagoDto registrar(Long facturaId, BigDecimal monto, MedioPago medio, String referencia) {
        if (facturaId == null) {
            throw new IllegalArgumentException("El identificador de la factura es obligatorio");
        }
        Factura factura = facturaRepository.findById(facturaId)
                .orElseThrow(() -> new EntityNotFoundException("No existe la factura " + facturaId));

        validador.exigir(monto != null && monto.signum() > 0, "monto",
                "El monto del pago debe ser mayor a cero");
        validador.exigir(medio != null, "medio", "El medio de pago es obligatorio");
        validador.exigir(monto.compareTo(factura.saldo()) <= 0, "monto",
                "El monto del pago excede el saldo pendiente de la factura (" + factura.saldo() + ")");

        Long usuarioId = usuarioActual.id();
        LocalDate fechaPago = LocalDate.now(ZONA_MEXICO);
        Pago pago = new Pago(factura, monto, fechaPago, medio,
                referencia != null && !referencia.isBlank() ? referencia.trim() : null,
                usuarioId);
        factura.registrarPago(pago);
        facturaRepository.saveAndFlush(factura);

        Pago guardado = pagoRepository.findByFacturaIdOrderByFechaAscIdAsc(facturaId).stream()
                .reduce((primero, segundo) -> segundo)
                .orElse(pago);

        PagoDto dto = aDto(guardado);
        auditoria.registrar(guardado, null, dto, AccionAuditoria.CREAR);
        publicadorEventos.publicar(new PagoRegistrado(guardado.getId()));
        return dto;
    }

    @Transactional(readOnly = true)
    public List<PagoDto> listarPorFactura(Long facturaId) {
        return pagoRepository.findByFacturaIdOrderByFechaAscIdAsc(facturaId).stream()
                .map(this::aDto)
                .toList();
    }

    private PagoDto aDto(Pago p) {
        return new PagoDto(
                p.getId(),
                p.getFactura().getId(),
                p.getMonto(),
                p.getFecha(),
                p.getMedio(),
                p.getReferencia(),
                p.getRegistradoPorUsuarioId());
    }
}
