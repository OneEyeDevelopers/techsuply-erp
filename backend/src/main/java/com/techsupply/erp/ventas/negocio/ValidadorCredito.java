package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.componentes.validacion.ExcepcionValidacion;
import com.techsupply.erp.maestra.api.ClienteDto;
import com.techsupply.erp.ventas.api.CreditoDisponibleDto;
import java.math.BigDecimal;

public class ValidadorCredito {

    public CreditoDisponibleDto calcularEstadoCredito(ClienteDto cliente,
            BigDecimal saldoComprometido, BigDecimal saldoFacturado) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        BigDecimal comprometido = nuloACero(saldoComprometido);
        BigDecimal facturado = nuloACero(saldoFacturado);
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

    public void validar(ClienteDto cliente, BigDecimal saldoComprometido,
            BigDecimal saldoFacturado, BigDecimal montoOperacion) {
        if (montoOperacion == null || montoOperacion.signum() < 0) {
            throw new IllegalArgumentException("El monto de la operación no puede ser negativo");
        }
        CreditoDisponibleDto estado = calcularEstadoCredito(cliente, saldoComprometido, saldoFacturado);
        if (!estado.clienteActivo()) {
            throw new ExcepcionValidacion("clienteId",
                    "El cliente " + estado.nombreCliente() + " se encuentra inactivo");
        }
        if (montoOperacion.compareTo(estado.creditoDisponible()) > 0) {
            throw new ExcepcionValidacion("limiteCredito",
                    String.format("Crédito insuficiente para %s: disponible %s, requerido %s",
                            estado.nombreCliente(),
                            estado.creditoDisponible(),
                            montoOperacion));
        }
    }

    private static BigDecimal nuloACero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
