package com.unev.sige.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Valida códigos de solicitud de récord académico o transcript institucional en el SIGE.
 */
public final class ValidadorCodigoSolicitudTranscript {

    private static final Pattern PATRON = Pattern.compile("^TRNS-\\d{4}-\\d{5}$");

    private ValidadorCodigoSolicitudTranscript() {}

    public static boolean esCodigoValido(String codigo) {
        return codigo != null && PATRON.matcher(codigo.trim().toUpperCase()).matches();
    }

    public static String generarResumen(String codigo, String cueEstudiante, String destino, boolean sellado) {
        Objects.requireNonNull(cueEstudiante);
        Objects.requireNonNull(destino);
        if (!esCodigoValido(codigo)) {
            throw new IllegalArgumentException("Formato esperado: TRNS-YYYY-XXXXX");
        }
        if (!cueEstudiante.startsWith("SIGE-") || destino.isBlank()) {
            throw new IllegalArgumentException("CUE de estudiante y destino son obligatorios");
        }
        return "Transcript " + codigo.trim().toUpperCase() + " | CUE: " + cueEstudiante.trim()
                + " | Destino: " + destino.trim() + " | Sellado: " + (sellado ? "Sí" : "No");
    }
}
