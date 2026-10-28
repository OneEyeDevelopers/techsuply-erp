package com.techsupply.erp.comun.eventos;

import com.techsupply.erp.comun.tipos.JsonCodec;
import com.techsupply.erp.comun.tipos.JsonConvertible;
import java.math.BigDecimal;
import java.util.Map;

public record PartidaContableEvento(
        Long cuentaId,
        int linea,
        BigDecimal debe,
        BigDecimal haber) implements JsonConvertible {

    public PartidaContableEvento {
        if (cuentaId == null || linea < 1 || debe == null || haber == null
                || debe.signum() < 0 || haber.signum() < 0
                || (debe.signum() == 0 && haber.signum() == 0)
                || (debe.signum() > 0 && haber.signum() > 0)) {
            throw new IllegalArgumentException("Datos de partida contable inválidos");
        }
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("cuentaId", cuentaId, "linea", linea, "debe", debe, "haber", haber);
    }

    public static PartidaContableEvento fromJson(String json, JsonCodec codec) {
        return codec.fromJson(json, PartidaContableEvento.class);
    }
}
