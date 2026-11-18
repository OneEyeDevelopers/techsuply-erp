package com.techsupply.erp.componentes.busqueda;

import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

public final class ConstructorEspecificaciones<E> {

    private Specification<E> specification = (root, query, builder) -> builder.conjunction();

    public ConstructorEspecificaciones<E> igual(String campo, Object valor) {
        if (valor != null) {
            specification = specification.and((root, query, builder) ->
                    builder.equal(root.get(campo), valor));
        }
        return this;
    }

    public ConstructorEspecificaciones<E> contiene(String campo, String valor) {
        if (valor != null && !valor.isBlank()) {
            specification = specification.and((root, query, builder) ->
                    builder.like(builder.lower(root.get(campo).as(String.class)),
                            "%" + valor.toLowerCase() + "%"));
        }
        return this;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public ConstructorEspecificaciones<E> mayorQue(String campo, Comparable valor) {
        if (valor != null) {
            specification = specification.and((root, query, builder) ->
                    builder.greaterThan((Path) root.get(campo), valor));
        }
        return this;
    }

    public Specification<E> construir() {
        return specification;
    }

    public static <E> ConstructorEspecificaciones<E> desde(FiltroBusqueda filtro) {
        ConstructorEspecificaciones<E> constructor = new ConstructorEspecificaciones<>();
        filtro.filtros().forEach(constructor::contiene);
        return constructor;
    }

    public static <E> Specification<E> construir(FiltroBusqueda filtro, String... camposTexto) {
        ConstructorEspecificaciones<E> constructor = new ConstructorEspecificaciones<>();
        String q = filtro.filtros().get("q");
        if (q != null && !q.isBlank() && camposTexto != null) {
            Specification<E> texto = (root, query, builder) -> builder.disjunction();
            for (String campo : camposTexto) {
                if (campo != null && !campo.isBlank()) {
                    final String campoFinal = campo;
                    texto = texto.or((root, query, builder) ->
                            builder.like(builder.lower(root.get(campoFinal).as(String.class)),
                                    "%" + q.toLowerCase() + "%"));
                }
            }
            constructor.specification = constructor.specification.and(texto);
        }
        filtro.filtros().forEach((campo, valor) -> {
            if (!"q".equals(campo) && valor != null && !valor.isBlank()) {
                constructor.contiene(campo, valor);
            }
        });
        return constructor.construir();
    }
}
