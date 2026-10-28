package com.techsupply.erp.comun.tipos;

import java.util.Map;

/**
 * Contrato de intercambio JSON independiente del transporte y de la implementación
 * concreta de serialización.
 */
public interface JsonConvertible {

    Map<String, Object> toMap();

    default String toJson(JsonCodec codec) {
        return codec.toJson(toMap());
    }
}
