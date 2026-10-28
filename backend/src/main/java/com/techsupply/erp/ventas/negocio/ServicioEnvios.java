package com.techsupply.erp.ventas.negocio;

import com.techsupply.erp.maestra.dominio.RutaEntrega;
import com.techsupply.erp.ventas.dominio.EstadoEnvio;
import com.techsupply.erp.ventas.dominio.OrdenVenta;
import com.techsupply.erp.ventas.integracion.TransportistaGateway;
import org.springframework.stereotype.Service;

@Service
public class ServicioEnvios {

    private final TransportistaGateway transportista;

    public ServicioEnvios(TransportistaGateway transportista) {
        if (transportista == null) {
            throw new IllegalArgumentException("El gateway de transportista es obligatorio");
        }
        this.transportista = transportista;
    }

    public String crearEnvio(OrdenVenta orden, RutaEntrega ruta) {
        return transportista.crearEnvio(orden, ruta);
    }

    public EstadoEnvio consultarEstado(String referencia) {
        return transportista.consultarEstado(referencia);
    }

    public void cancelarEnvio(String referencia) {
        transportista.cancelarEnvio(referencia);
    }
}
