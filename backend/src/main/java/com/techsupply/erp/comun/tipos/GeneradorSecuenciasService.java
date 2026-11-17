package com.techsupply.erp.comun.tipos;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GeneradorSecuenciasService {

    private static final int LONGITUD_MAXIMA_FOLIO = 20;

    private final SecuenciaRepository secuenciaRepository;

    public GeneradorSecuenciasService(SecuenciaRepository secuenciaRepository) {
        this.secuenciaRepository = secuenciaRepository;
    }

    @Transactional
    public String generarFolio(String tipoDocumento) {
        if (tipoDocumento == null || tipoDocumento.isBlank()) {
            throw new IllegalArgumentException("El tipo de documento es obligatorio");
        }
        String prefijo = prefijoPorDefecto(tipoDocumento);
        return generarFolio(tipoDocumento, prefijo);
    }

    @Transactional
    public String generarFolio(String tipoDocumento, String prefijo) {
        if (tipoDocumento == null || tipoDocumento.isBlank()) {
            throw new IllegalArgumentException("El tipo de documento es obligatorio");
        }
        if (prefijo == null || prefijo.isBlank()) {
            throw new IllegalArgumentException("El prefijo es obligatorio");
        }

        String tipoNormalizado = tipoDocumento.trim();
        String prefijoNormalizado = prefijo.trim();
        Secuencia secuencia = secuenciaRepository.findByTipoDocumento(tipoNormalizado)
                .orElseGet(() -> secuenciaRepository.save(
                        new Secuencia(tipoNormalizado, prefijoNormalizado)));

        long siguiente = secuencia.siguiente();
        String folio = secuencia.getPrefijo() + "-" + String.format("%06d", siguiente);
        if (folio.length() > LONGITUD_MAXIMA_FOLIO) {
            throw new IllegalArgumentException(
                    "El folio excede la longitud máxima de " + LONGITUD_MAXIMA_FOLIO + " caracteres");
        }

        secuenciaRepository.save(secuencia);
        return folio;
    }

    private static String prefijoPorDefecto(String tipoDocumento) {
        String tipo = tipoDocumento.trim().toUpperCase();
        return switch (tipo) {
            case "ORDEN_COMPRA", "ORDEN DE COMPRA" -> "OC";
            case "RECEPCION", "RECEPCIÓN" -> "REC";
            default -> {
                String[] palabras = tipo.split("[^A-Z0-9]+");
                StringBuilder prefijo = new StringBuilder();
                for (String palabra : palabras) {
                    if (!palabra.isEmpty()) {
                        prefijo.append(palabra.charAt(0));
                    }
                }
                yield prefijo.length() == 0 ? "DOC" : prefijo.toString();
            }
        };
    }
}
