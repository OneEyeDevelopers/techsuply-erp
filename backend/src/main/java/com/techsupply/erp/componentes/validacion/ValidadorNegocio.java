package com.techsupply.erp.componentes.validacion;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import org.springframework.stereotype.Component;

@Component
public class ValidadorNegocio {

    public void exigir(boolean condicion, String campo, String mensaje) {
        if (!condicion) {
            throw new ExcepcionValidacion(campo, mensaje);
        }
    }

    public void validar(Map<String, BooleanSupplier> reglas) {
        Map<String, String> errores = new LinkedHashMap<>();
        reglas.forEach((campo, regla) -> {
            if (!regla.getAsBoolean()) {
                errores.put(campo, "Valor inválido");
            }
        });
        if (!errores.isEmpty()) {
            throw new ExcepcionValidacion(errores);
        }
    }
}
