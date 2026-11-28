package com.unev.sige.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Valida códigos de certificados de participación en talleres, ferias y actividades institucionales del SIGE.
 */
public final class ValidadorCertificadoParticipacion {

    private static final Pattern PATRON = Pattern.compile("^CERT-\\d{4}-\\d{4}$");

    private ValidadorCertificadoParticipacion() {}

    public static boolean esCodigoValido(String codigo) {
        return codigo != null && PATRON.matcher(codigo.trim()).matches();
    }

    public static String generarResumen(String codigo, String participante, String actividad) {
        Objects.requireNonNull(participante);
        Objects.requireNonNull(actividad);
        if (!esCodigoValido(codigo)) {
            throw new IllegalArgumentException("Código de certificado inválido; formato esperado CERT-YYYY-XXXX");
        }
        if (participante.isBlank() || actividad.isBlank()) {
            throw new IllegalArgumentException("Participante y actividad son obligatorios");
        }
        return "Certificado " + codigo.trim() + " emitido a " + participante.trim() + " por: " + actividad.trim();
    }
}
