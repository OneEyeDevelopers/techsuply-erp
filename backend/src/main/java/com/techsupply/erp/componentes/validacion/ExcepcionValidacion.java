package com.techsupply.erp.componentes.validacion;

import java.util.Map;

public class ExcepcionValidacion extends RuntimeException {

    private final Map<String, String> erroresPorCampo;

    public ExcepcionValidacion(Map<String, String> erroresPorCampo) {
        super("La validación de negocio falló");
        this.erroresPorCampo = Map.copyOf(erroresPorCampo);
    }

    public ExcepcionValidacion(String campo, String mensaje) {
        this(Map.of(campo, mensaje));
    }

    public Map<String, String> getErroresPorCampo() {
        return erroresPorCampo;
    }
}
