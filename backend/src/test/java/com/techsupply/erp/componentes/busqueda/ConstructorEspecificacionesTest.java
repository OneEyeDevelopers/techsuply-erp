package com.techsupply.erp.componentes.busqueda;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

class ConstructorEspecificacionesTest {

    @Test
    void construyeFiltroTextoPaginacionYOrdenamiento() {
        FiltroBusqueda filtro = new FiltroBusqueda(
                2, 25, "nombre", Sort.Direction.DESC,
                Map.of("q", "laptop", "activo", "true"));

        Specification<Object> specification =
                ConstructorEspecificaciones.construir(filtro, "nombre", "descripcion");

        assertNotNull(specification);
        assertEquals(2, filtro.pagina());
        assertEquals(25, filtro.tamanio());
        assertEquals("nombre", filtro.orden());
        assertEquals(Sort.Direction.DESC, filtro.direccion());
    }

    @Test
    void usaValoresPredeterminados() {
        FiltroBusqueda filtro = FiltroBusqueda.predeterminado();
        assertEquals(0, filtro.pagina());
        assertEquals(20, filtro.tamanio());
        assertEquals(Sort.Direction.ASC, filtro.direccion());
    }
}
