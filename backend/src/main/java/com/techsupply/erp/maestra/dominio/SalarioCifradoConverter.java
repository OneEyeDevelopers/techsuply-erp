package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

@Converter
public class SalarioCifradoConverter implements AttributeConverter<BigDecimal, byte[]> {

    @Override
    public byte[] convertToDatabaseColumn(BigDecimal salario) {
        return salario == null ? null : salario.toPlainString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public BigDecimal convertToEntityAttribute(byte[] valor) {
        return valor == null ? null : new BigDecimal(new String(valor, StandardCharsets.UTF_8));
    }
}
