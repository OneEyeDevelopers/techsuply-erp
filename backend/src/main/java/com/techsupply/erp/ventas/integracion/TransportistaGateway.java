package com.techsupply.erp.ventas.integracion;

import com.techsupply.erp.maestra.dominio.RutaEntrega;
import com.techsupply.erp.ventas.dominio.EstadoEnvio;
import com.techsupply.erp.ventas.dominio.OrdenVenta;

public interface TransportistaGateway {

    String crearEnvio(OrdenVenta orden, RutaEntrega ruta);

    default String crearEnvio(String pedidoId) {
        if (pedidoId == null || pedidoId.isBlank()) {
            throw new IllegalArgumentException("El identificador del pedido es obligatorio");
        }
        throw new UnsupportedOperationException("Use crearEnvio con la orden y la ruta");
    }

    EstadoEnvio consultarEstado(String referencia);

    void cancelarEnvio(String referencia);
}
