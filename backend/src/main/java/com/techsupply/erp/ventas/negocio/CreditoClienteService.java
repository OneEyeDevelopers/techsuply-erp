package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.ventas.api.CreditoDisponibleDto;
import com.techsupply.erp.ventas.api.FacturaContableDto;
import com.techsupply.erp.ventas.api.FacturaDto;
import com.techsupply.erp.ventas.api.PagoContableDto;
import com.techsupply.erp.ventas.api.RemisionContableDto;
import com.techsupply.erp.ventas.api.VentasApi;
import com.techsupply.erp.ventas.datos.FacturaRepository;
import com.techsupply.erp.ventas.datos.OrdenVentaRepository;
import com.techsupply.erp.ventas.datos.PagoRepository;
import com.techsupply.erp.ventas.datos.RemisionRepository;
import com.techsupply.erp.ventas.dominio.EstadoOrdenVenta;
import com.techsupply.erp.ventas.dominio.Factura;
import com.techsupply.erp.ventas.dominio.Pago;
import com.techsupply.erp.ventas.dominio.Remision;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreditoClienteService implements VentasApi {

    private static final List<EstadoOrdenVenta> ESTADOS_COMPROMETIDOS =
            List.of(EstadoOrdenVenta.CONFIRMADA, EstadoOrdenVenta.REMITIDA);

    private final GestionMaestraApi gestionMaestraApi;
    private final OrdenVentaRepository ordenVentaRepository;
    private final FacturaRepository facturaRepository;
    private final RemisionRepository remisionRepository;
    private final PagoRepository pagoRepository;
    private final FacturaService facturaService;
    private final ValidadorCredito validadorCredito;

    public CreditoClienteService(GestionMaestraApi gestionMaestraApi,
            OrdenVentaRepository ordenVentaRepository,
            FacturaRepository facturaRepository) {
        this(gestionMaestraApi, ordenVentaRepository, facturaRepository, null, null, null);
    }

    @Autowired
    public CreditoClienteService(GestionMaestraApi gestionMaestraApi,
            OrdenVentaRepository ordenVentaRepository,
            FacturaRepository facturaRepository,
            RemisionRepository remisionRepository,
            PagoRepository pagoRepository,
            FacturaService facturaService) {
        this.gestionMaestraApi = gestionMaestraApi;
        this.ordenVentaRepository = ordenVentaRepository;
        this.facturaRepository = facturaRepository;
        this.remisionRepository = remisionRepository;
        this.pagoRepository = pagoRepository;
        this.facturaService = facturaService;
        this.validadorCredito = new ValidadorCredito();
    }

    @Override
    @Transactional(readOnly = true)
    public CreditoDisponibleDto consultarCreditoDisponible(Long clienteId) {
        if (clienteId == null) {
            throw new IllegalArgumentException("El identificador del cliente es obligatorio");
        }
        ClienteDto cliente = gestionMaestraApi.consultarCliente(clienteId);
        BigDecimal comprometido = ordenVentaRepository.sumarTotalPorClienteYEstados(
                clienteId, ESTADOS_COMPROMETIDOS);
        BigDecimal facturado = facturaRepository.sumarSaldoPendientePorCliente(clienteId);
        return validadorCredito.calcularEstadoCredito(cliente, comprometido, facturado);
    }

    @Override
    @Transactional(readOnly = true)
    public RemisionContableDto consultarRemisionContable(Long remisionId) {
        if (remisionId == null || remisionRepository == null) {
            throw new IllegalArgumentException("El identificador de la remisión es obligatorio");
        }
        Remision remision = remisionRepository.findById(remisionId)
                .orElseThrow(() -> new NoSuchElementException("No existe remisión con identificador " + remisionId));
        BigDecimal costoTotal = remision.getDetalles().stream()
                .map(d -> d.getCostoUnitario().multiply(BigDecimal.valueOf(d.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        return new RemisionContableDto(
                remision.getId(),
                remision.getNumero(),
                remision.getFecha(),
                remision.getOrdenVenta().getId(),
                costoTotal);
    }

    @Override
    @Transactional(readOnly = true)
    public FacturaContableDto consultarFacturaContable(Long facturaId) {
        if (facturaId == null) {
            throw new IllegalArgumentException("El identificador de la factura es obligatorio");
        }
        Factura factura = facturaRepository.findById(facturaId)
                .orElseThrow(() -> new NoSuchElementException("No existe factura con identificador " + facturaId));
        return new FacturaContableDto(
                factura.getId(),
                factura.getNumero(),
                factura.getFecha(),
                factura.getRemision().getId(),
                factura.getMontoBase(),
                factura.getImpuestos(),
                factura.total());
    }

    @Override
    @Transactional(readOnly = true)
    public PagoContableDto consultarPagoContable(Long pagoId) {
        if (pagoId == null || pagoRepository == null) {
            throw new IllegalArgumentException("El identificador del pago es obligatorio");
        }
        Pago pago = pagoRepository.findById(pagoId)
                .orElseThrow(() -> new NoSuchElementException("No existe pago con identificador " + pagoId));
        Factura factura = pago.getFactura();
        return new PagoContableDto(
                pago.getId(),
                factura.getId(),
                factura.getNumero(),
                pago.getFecha(),
                pago.getMonto());
    }

    @Override
    @Transactional
    public FacturaDto emitirFacturaDesdeRemision(Long remisionId) {
        if (facturaService == null) {
            throw new IllegalStateException("Servicio de facturación no disponible");
        }
        return facturaService.emitirDesdeRemision(remisionId);
    }

    @Transactional(readOnly = true)
    public void validarCreditoParaMonto(Long clienteId, BigDecimal montoOperacion) {
        if (clienteId == null) {
            throw new IllegalArgumentException("El identificador del cliente es obligatorio");
        }
        ClienteDto cliente = gestionMaestraApi.consultarCliente(clienteId);
        BigDecimal comprometido = ordenVentaRepository.sumarTotalPorClienteYEstados(
                clienteId, ESTADOS_COMPROMETIDOS);
        BigDecimal facturado = facturaRepository.sumarSaldoPendientePorCliente(clienteId);
        validadorCredito.validar(cliente, comprometido, facturado, montoOperacion);
    }
}
