package com.techsupply.erp.maestra.dominio;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

@Converter
public class SalarioCifradoConverter implements AttributeConverter<BigDecimal, byte[]> {

    private static final String KEY_ENVIRONMENT_VARIABLE = "SALARIO_CIFRADO_KEY";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;
    private final SecureRandom random = new SecureRandom();

    @Override
    public byte[] convertToDatabaseColumn(BigDecimal salario) {
        if (salario == null) {
            return null;
        }
        try {
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key(), new GCMParameterSpec(TAG_LENGTH, iv));
            byte[] encrypted = cipher.doFinal(salario.toPlainString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return ByteBuffer.allocate(iv.length + encrypted.length).put(iv).put(encrypted).array();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("No se pudo cifrar el salario", exception);
        }
    }

    @Override
    public BigDecimal convertToEntityAttribute(byte[] valor) {
        if (valor == null) {
            return null;
        }
        try {
            ByteBuffer buffer = ByteBuffer.wrap(valor);
            byte[] iv = new byte[IV_LENGTH];
            buffer.get(iv);
            byte[] encrypted = new byte[buffer.remaining()];
            buffer.get(encrypted);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(TAG_LENGTH, iv));
            return new BigDecimal(new String(cipher.doFinal(encrypted),
                    java.nio.charset.StandardCharsets.UTF_8));
        } catch (GeneralSecurityException | RuntimeException exception) {
            throw new IllegalStateException("No se pudo descifrar el salario", exception);
        }
    }

    private SecretKeySpec key() {
        String encodedKey = System.getenv(KEY_ENVIRONMENT_VARIABLE);
        if (encodedKey == null || encodedKey.isBlank()) {
            throw new IllegalStateException(
                    "La variable de entorno " + KEY_ENVIRONMENT_VARIABLE + " es obligatoria");
        }
        try {
            byte[] key = Base64.getDecoder().decode(encodedKey);
            if (key.length != 16 && key.length != 24 && key.length != 32) {
                throw new IllegalArgumentException("La llave debe tener 128, 192 o 256 bits");
            }
            return new SecretKeySpec(key, "AES");
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("La llave de salario no es Base64 válida", exception);
        }
    }
}
