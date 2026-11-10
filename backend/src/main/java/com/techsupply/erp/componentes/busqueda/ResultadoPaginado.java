package com.techsupply.erp.componentes.busqueda;

import com.techsupply.erp.comun.tipos.JsonCodec;
import com.techsupply.erp.comun.tipos.JsonConvertible;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;

public record ResultadoPaginado<T>(List<T> contenido, int pagina, int tamanio, long totalElementos,
        int totalPaginas) implements JsonConvertible {

    public ResultadoPaginado {
        contenido = contenido == null ? List.of() : List.copyOf(contenido);
    }

    public static <T> ResultadoPaginado<T> de(Page<T> page) {
        return new ResultadoPaginado<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of("contenido", contenido, "pagina", pagina, "tamanio", tamanio,
                "totalElementos", totalElementos, "totalPaginas", totalPaginas);
    }

    public String toJson(JsonCodec codec) {
        return codec.toJson(toMap());
    }

    public static <T> ResultadoPaginado<T> fromJson(String json, JsonCodec codec,
            Class<T> tipo) {
        return codec.fromJson(json, ResultadoPaginado.class);
    }
}
