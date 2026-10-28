package com.techsupply.erp.componentes.busqueda;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.data.domain.Sort;

public record FiltroBusqueda(int pagina, int tamanio, String orden, Sort.Direction direccion,
        Map<String, String> filtros) {

    public FiltroBusqueda {
        if (pagina < 0 || tamanio < 1 || tamanio > 500) {
            throw new IllegalArgumentException("La página debe ser >= 0 y el tamaño debe estar entre 1 y 500");
        }
        orden = orden == null || orden.isBlank() ? "id" : orden;
        direccion = direccion == null ? Sort.Direction.ASC : direccion;
        filtros = filtros == null ? Map.of() : Map.copyOf(new LinkedHashMap<>(filtros));
    }

    public FiltroBusqueda(int pagina, int tamanio, String orden, Map<String, String> filtros) {
        this(pagina, tamanio, orden, Sort.Direction.ASC, filtros);
    }

    public static FiltroBusqueda predeterminado() {
        return new FiltroBusqueda(0, 20, "id", Sort.Direction.ASC, Map.of());
    }
}
