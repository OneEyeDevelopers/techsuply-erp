package com.techsupply.erp.comun.tipos;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class JsonCodec {

    private final ObjectMapper mapper;

    public JsonCodec(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public String toJson(Object objeto) {
        if (objeto == null) {
            return null;
        }
        try {
            return mapper.writeValueAsString(objeto);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Error al serializar a JSON", e);
        }
    }

    public <T> T fromJson(String json, Class<T> claseDestino) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return mapper.readValue(json, claseDestino);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "Error al deserializar desde JSON hacia " + claseDestino.getSimpleName(), e);
        }
    }
}
