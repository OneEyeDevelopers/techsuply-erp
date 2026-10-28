package com.techsupply.erp.ventas.integracion;

import org.springframework.stereotype.Component;
import com.techsupply.erp.maestra.dominio.RutaEntrega;
import com.techsupply.erp.ventas.dominio.EstadoEnvio;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TransportistaGatewaySimulado implements TransportistaGateway {

    @Override
    public String crearEnvio(OrdenVenta orden, RutaEntrega ruta) {
        if (orden == null || ruta == null) {
            throw new IllegalArgumentException("La orden y la ruta son obligatorias");
        }
        String referencia = "SIM-" + UUID.randomUUID();
        estados.put(referencia, EstadoEnvio.PENDIENTE);
        return referencia;
    }

    @Override
    public String crearEnvio(String pedidoId) {
        if (pedidoId == null || pedidoId.isBlank()) {
            throw new IllegalArgumentException("El identificador del pedido es obligatorio");
        }
        String referencia = "SIM-" + pedidoId;
        estados.put(referencia, EstadoEnvio.PENDIENTE);
        return referencia;
    }

    private final Map<String, EstadoEnvio> estados = new ConcurrentHashMap<>();

    @Override
    public EstadoEnvio consultarEstado(String referencia) {
        validarReferencia(referencia);
        return estados.getOrDefault(referencia, EstadoEnvio.INCIDENCIA);
    }

    @Override
    public void cancelarEnvio(String referencia) {
        validarReferencia(referencia);
        if (estados.replace(referencia, EstadoEnvio.INCIDENCIA) == null) {
            throw new IllegalArgumentException("No existe el envío " + referencia);
        }
    }

    private static void validarReferencia(String referencia) {
        if (referencia == null || referencia.isBlank()) {
            throw new IllegalArgumentException("La referencia del envío es obligatoria");
        }
    }
}
