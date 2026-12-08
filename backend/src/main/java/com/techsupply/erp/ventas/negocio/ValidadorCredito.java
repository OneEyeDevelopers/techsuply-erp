package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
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
public class ValidadorCredito implements VentasApi {

    private static final List<EstadoOrdenVenta> ESTADOS_COMPROMETIDOS =
            List.of(EstadoOrdenVenta.CONFIRMADA, EstadoOrdenVenta.REMITIDA);

    private final GestionMaestraApi gestionMaestraApi;
    private final OrdenVentaRepository ordenVentaRepository;
    private final FacturaRepository facturaRepository;

    public ValidadorCredito(GestionMaestraApi gestionMaestraApi,
            OrdenVentaRepository ordenVentaRepository,
            FacturaRepository facturaRepository) {
        this.gestionMaestraApi = gestionMaestraApi;
        this.ordenVentaRepository = ordenVentaRepository;
        this.facturaRepository = facturaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CreditoDisponibleDto consultarCreditoDisponible(Long clienteId) {
        if (clienteId == null) {
            throw new IllegalArgumentException("El identificador del cliente es obligatorio");
        }
        ClienteDto cliente = gestionMaestraApi.consultarCliente(clienteId);
        BigDecimal comprometido = nuloACero(ordenVentaRepository.sumarTotalPorClienteYEstados(
                clienteId, ESTADOS_COMPROMETIDOS));
        BigDecimal facturado = nuloACero(facturaRepository.sumarSaldoPendientePorCliente(clienteId));
        BigDecimal utilizado = comprometido.add(facturado);
        BigDecimal limite = nuloACero(cliente.limiteCredito());
        BigDecimal disponible = limite.subtract(utilizado);

        return new CreditoDisponibleDto(
                cliente.id(),
                cliente.nombre(),
                cliente.activo(),
                limite,
                comprometido,
                facturado,
                utilizado,
                disponible);
    }

    @Transactional(readOnly = true)
    public void validarCreditoParaMonto(Long clienteId, BigDecimal montoOperacion) {
        if (montoOperacion == null || montoOperacion.signum() < 0) {
            throw new IllegalArgumentException("El monto de la operación no puede ser negativo");
        }
        CreditoDisponibleDto estadoCredito = consultarCreditoDisponible(clienteId);
        if (!estadoCredito.clienteActivo()) {
            throw new ExcepcionValidacion("clienteId",
                    "El cliente " + estadoCredito.nombreCliente() + " se encuentra inactivo");
        }
        if (montoOperacion.compareTo(estadoCredito.creditoDisponible()) > 0) {
            throw new ExcepcionValidacion("limiteCredito",
                    String.format("Crédito insuficiente para %s: disponible %s, requerido %s",
                            estadoCredito.nombreCliente(),
                            estadoCredito.creditoDisponible(),
                            montoOperacion));
        }
    }

    private static BigDecimal nuloACero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
