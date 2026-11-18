package com.techsupply.erp.componentes.auditoria;

import com.techsupply.erp.comun.tipos.JsonCodec;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.lang.reflect.Field;
import java.util.Locale;

@Service
public class ServicioAuditoria {

    private final RegistroAuditoriaPort repositorio;
    private final JsonCodec jsonCodec;

    public ServicioAuditoria(RegistroAuditoriaPort repositorio, JsonCodec jsonCodec) {
        this.repositorio = repositorio;
        this.jsonCodec = jsonCodec;
    }

    @Transactional
    public void registrar(Object referencia, Object anterior, Object nuevo,
            AccionAuditoria accion) {
        if (referencia == null) {
            repositorio.guardar("desconocida", null, accion,
                    jsonCodec.toJson(anterior), jsonCodec.toJson(nuevo));
            return;
        }
        Class<?> tipo = referencia.getClass();
        String tabla = tabla(tipo);
        Long registroId = registroId(referencia, tipo);
        repositorio.guardar(tabla, registroId, accion,
                jsonCodec.toJson(anterior), jsonCodec.toJson(nuevo));
    }

    @Transactional
    public void registrar(String tabla, Long registroId, Object anterior, Object nuevo,
            AccionAuditoria accion) {
        repositorio.guardar(tabla == null || tabla.isBlank() ? "desconocida" : tabla,
                registroId, accion, jsonCodec.toJson(anterior), jsonCodec.toJson(nuevo));
    }

    private static String tabla(Class<?> tipo) {
        Table table = tipo.getAnnotation(Table.class);
        if (table != null && !table.name().isBlank()) {
            return table.name();
        }
        String simpleName = tipo.getSimpleName();
        if (simpleName.isBlank()) {
            return "desconocida";
        }
        String snakeCase = simpleName
                .replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .replaceAll("([A-Z]+)([A-Z][a-z])", "$1_$2")
                .toLowerCase(Locale.ROOT);
        return snakeCase.endsWith("s") ? snakeCase : snakeCase + "s";
    }

    private static Long registroId(Object referencia, Class<?> tipo) {
        Class<?> actual = tipo;
        while (actual != null && actual != Object.class) {
            for (Field field : actual.getDeclaredFields()) {
                if (field.isAnnotationPresent(Id.class)) {
                    try {
                        field.setAccessible(true);
                        Object valor = field.get(referencia);
                        if (valor instanceof Number numero) {
                            return numero.longValue();
                        }
                        if (valor != null) {
                            try {
                                return Long.valueOf(valor.toString());
                            } catch (NumberFormatException ignored) {
                                return null;
                            }
                        }
                    } catch (IllegalAccessException exception) {
                        return null;
                    }
                }
            }
            actual = actual.getSuperclass();
        }
        return null;
    }
}
