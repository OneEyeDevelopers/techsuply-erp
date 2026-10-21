package com.techsupply.erp.ventas.integracion;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"dev", "test"})
public class TransportistaGatewaySimulado implements TransportistaGateway {

    @Override
    public String crearEnvio(String pedidoId) {
        return "SIM-" + pedidoId;
    }
}
