package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.maestra.api.GestionMaestraApi;
import com.techsupply.erp.ventas.api.CreditoDisponibleDto;
import com.techsupply.erp.ventas.api.VentasApi;
import com.techsupply.erp.ventas.datos.FacturaRepository;
import com.techsupply.erp.ventas.datos.OrdenVentaRepository;
import com.techsupply.erp.ventas.dominio.EstadoOrdenVenta;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreditoClienteService implements VentasApi {

    private static final List<EstadoOrdenVenta> ESTADOS_COMPROMETIDOS =
            List.of(EstadoOrdenVenta.CONFIRMADA, EstadoOrdenVenta.REMITIDA);

    private final GestionMaestraApi gestionMaestraApi;
    private final OrdenVentaRepository ordenVentaRepository;
    private final FacturaRepository facturaRepository;
    private final ValidadorCredito validadorCredito;

    public CreditoClienteService(GestionMaestraApi gestionMaestraApi,
            OrdenVentaRepository ordenVentaRepository,
            FacturaRepository facturaRepository) {
        this.gestionMaestraApi = gestionMaestraApi;
        this.ordenVentaRepository = ordenVentaRepository;
        this.facturaRepository = facturaRepository;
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
